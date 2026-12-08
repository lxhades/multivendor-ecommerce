package com.inventory_service.domain.model.entity;

import com.inventory_service.domain.model.enums.StockMovementReference;
import com.inventory_service.domain.model.enums.StockMovementType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Một dòng lịch sử kho, bất biến sau khi tạo. */
public final class StockMovement {

    private final UUID id;
    private final UUID inventoryId;
    private final UUID variantId;
    private final UUID productId;
    private final UUID shopId;
    private final StockMovementType type;
    private final long onHandDelta;
    private final long reservedDelta;
    private final long onHandAfter;
    private final long reservedAfter;
    private final StockMovementReference referenceType;
    private final UUID referenceId;
    private final UUID actorId;
    private final String note;
    private final Instant createdAt;

    public StockMovement(UUID id, UUID inventoryId, UUID variantId, UUID productId, UUID shopId,
                         StockMovementType type, long onHandDelta, long reservedDelta,
                         long onHandAfter, long reservedAfter,
                         StockMovementReference referenceType, UUID referenceId,
                         UUID actorId, String note, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.inventoryId = Objects.requireNonNull(inventoryId);
        this.variantId = Objects.requireNonNull(variantId);
        this.productId = Objects.requireNonNull(productId);
        this.shopId = Objects.requireNonNull(shopId);
        this.type = Objects.requireNonNull(type);
        if (onHandDelta == 0 && reservedDelta == 0) {
            throw new IllegalArgumentException("Biến động kho phải làm đổi ít nhất một số lượng");
        }
        if (onHandAfter < 0 || reservedAfter < 0) {
            throw new IllegalArgumentException("Số lượng sau biến động không hợp lệ");
        }
        this.onHandDelta = onHandDelta;
        this.reservedDelta = reservedDelta;
        this.onHandAfter = onHandAfter;
        this.reservedAfter = reservedAfter;
        this.referenceType = Objects.requireNonNull(referenceType);
        this.referenceId = referenceId;
        this.actorId = actorId;
        this.note = note == null || note.isBlank() ? null : note.strip();
        if (this.note != null && this.note.length() > 500) {
            throw new IllegalArgumentException("Ghi chú tối đa 500 ký tự");
        }
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public UUID getId() { return id; }
    public UUID getInventoryId() { return inventoryId; }
    public UUID getVariantId() { return variantId; }
    public UUID getProductId() { return productId; }
    public UUID getShopId() { return shopId; }
    public StockMovementType getType() { return type; }
    public long getOnHandDelta() { return onHandDelta; }
    public long getReservedDelta() { return reservedDelta; }
    public long getOnHandAfter() { return onHandAfter; }
    public long getReservedAfter() { return reservedAfter; }
    public StockMovementReference getReferenceType() { return referenceType; }
    public UUID getReferenceId() { return referenceId; }
    public UUID getActorId() { return actorId; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
