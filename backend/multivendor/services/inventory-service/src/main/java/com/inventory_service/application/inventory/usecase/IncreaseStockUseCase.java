package com.inventory_service.application.inventory.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.inventory_service.application.inventory.command.IncreaseStockCommand;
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
public class IncreaseStockUseCase {

    private final InventoryRepository inventoryRepository;
    private final Clock clock;
    private final StockMovementRecorder recorder;

    public IncreaseStockUseCase(
            InventoryRepository inventoryRepository,
            Clock clock,
            StockMovementRecorder recorder
    ) {
        this.recorder = Objects.requireNonNull(recorder);
        this.inventoryRepository = Objects.requireNonNull(inventoryRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    public InventoryResponse execute(IncreaseStockCommand command) {
        return execute(command, null, null);
    }

    /** {@code actorId} và {@code note} ghi vào lịch sử kho; có thể null. */
    @Transactional
    public InventoryResponse execute(IncreaseStockCommand command, UUID actorId, String note) {

        Inventory inventory = inventoryRepository
                .findByVariantId(command.variantId())
                .orElseThrow(() -> new DomainException(
                        ErrorCode.INVENTORY_NOT_FOUND
                ));

        Before before = Before.of(inventory);
        Instant now = clock.instant();
        inventory.increaseStock(command.quantity(), now);

        Inventory saved = inventoryRepository.save(inventory);
        recorder.recordManual(saved, before, StockMovementType.INBOUND, actorId, note, now);

        return InventoryResponse.from(saved);
    }
}