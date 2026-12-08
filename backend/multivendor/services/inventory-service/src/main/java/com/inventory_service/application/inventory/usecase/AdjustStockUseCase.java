package com.inventory_service.application.inventory.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.inventory_service.application.inventory.command.AdjustStockCommand;
import com.inventory_service.application.inventory.dto.InventoryResponse;
import com.inventory_service.application.stockmovement.StockMovementRecorder;
import com.inventory_service.application.stockmovement.StockMovementRecorder.Before;
import com.inventory_service.domain.model.enums.StockMovementType;
import com.inventory_service.domain.model.aggregate.Inventory;
import com.inventory_service.domain.repository.InventoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
public class AdjustStockUseCase {

    private final InventoryRepository inventoryRepository;
    private final Clock clock;
    private final StockMovementRecorder recorder;

    public AdjustStockUseCase(
            InventoryRepository inventoryRepository,
            Clock clock,
            StockMovementRecorder recorder
    ) {
        this.recorder = recorder;
        this.inventoryRepository = inventoryRepository;
        this.clock = clock;
    }

    public InventoryResponse execute(AdjustStockCommand command) {
        return execute(command, null, null);
    }

    /** {@code actorId} và {@code note} ghi vào lịch sử kho; có thể null. */
    @Transactional
    public InventoryResponse execute(AdjustStockCommand command, UUID actorId, String note) {
        Objects.requireNonNull(command);
        Objects.requireNonNull(command.variantId());

        Inventory inventory = inventoryRepository
                .findByVariantId(command.variantId())
                .orElseThrow(() -> new DomainException(
                        ErrorCode.VARIENT_INVENTORY_NOT_FOUND
                ));

        Before before = Before.of(inventory);
        Instant now = clock.instant();
        inventory.adjustStock(command.newQuantity(), now);

        Inventory saved = inventoryRepository.save(inventory);
        recorder.recordManual(saved, before, StockMovementType.ADJUSTMENT, actorId, note, now);

        return InventoryResponse.from(saved);
    }
}