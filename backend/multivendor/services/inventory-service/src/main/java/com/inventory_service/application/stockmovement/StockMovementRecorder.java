package com.inventory_service.application.stockmovement;

import com.inventory_service.domain.model.aggregate.Inventory;
import com.inventory_service.domain.model.entity.StockMovement;
import com.inventory_service.domain.model.enums.StockMovementReference;
import com.inventory_service.domain.model.enums.StockMovementType;
import com.inventory_service.domain.repository.StockMovementRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Ghi lịch sử kho. Use case chụp {@link Before} trước khi đổi tồn, đổi tồn, rồi gọi {@code record};
 * chạy trong cùng transaction nên lịch sử và số tồn luôn khớp nhau.
 */
@Component
public class StockMovementRecorder {

    /** Số lượng của kho trước khi thay đổi. */
    public record Before(long onHand, long reserved) {
        public static Before of(Inventory inventory) {
            return new Before(inventory.getOnHandQuantity(), inventory.getReservedQuantity());
        }
    }

    private final StockMovementRepository repository;

    public StockMovementRecorder(StockMovementRepository repository) {
        this.repository = repository;
    }

    /** Thay đổi do đơn hàng (giữ, nhả, xuất kho); không có người thao tác. */
    public void recordForOrder(Inventory inventory, Before before, StockMovementType type,
                               UUID orderId, Instant now) {
        record(inventory, before, type, StockMovementReference.ORDER, orderId, null, null, now);
    }

    /** Thay đổi do người dùng thao tác tay. Bỏ qua nếu số lượng không đổi. */
    public void recordManual(Inventory inventory, Before before, StockMovementType type,
                             UUID actorId, String note, Instant now) {
        record(inventory, before, type, StockMovementReference.MANUAL, null, actorId, note, now);
    }

    private void record(Inventory inventory, Before before, StockMovementType type,
                        StockMovementReference referenceType, UUID referenceId,
                        UUID actorId, String note, Instant now) {
        long onHandDelta = inventory.getOnHandQuantity() - before.onHand();
        long reservedDelta = inventory.getReservedQuantity() - before.reserved();
        if (onHandDelta == 0 && reservedDelta == 0) {
            return;
        }
        repository.save(new StockMovement(
                UUID.randomUUID(), inventory.getId(), inventory.getVariantId(),
                inventory.getProductId(), inventory.getShopId(), type,
                onHandDelta, reservedDelta,
                inventory.getOnHandQuantity(), inventory.getReservedQuantity(),
                referenceType, referenceId, actorId, note, now));
    }
}
