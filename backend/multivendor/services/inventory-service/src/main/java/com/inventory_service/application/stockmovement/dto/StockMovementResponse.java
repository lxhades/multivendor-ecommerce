package com.inventory_service.application.stockmovement.dto;

import com.inventory_service.application.stockmovement.port.StockMovementQueryPort;
import com.inventory_service.domain.model.enums.StockMovementType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StockMovementResponse(
        UUID id,
        UUID inventoryId,
        UUID variantId,
        UUID productId,
        UUID shopId,
        StockMovementType type,
        /** Thay đổi tồn thực: nhập dương, xuất âm. */
        long onHandDelta,
        /** Thay đổi số đang giữ cho đơn. */
        long reservedDelta,
        long onHandAfter,
        long reservedAfter,
        long availableAfter,
        String referenceType,
        UUID referenceId,
        UUID actorId,
        String note,
        Instant createdAt
) {
    public static StockMovementResponse from(StockMovementQueryPort.Row r) {
        return new StockMovementResponse(r.id(), r.inventoryId(), r.variantId(), r.productId(), r.shopId(),
                r.type(), r.onHandDelta(), r.reservedDelta(), r.onHandAfter(), r.reservedAfter(),
                r.onHandAfter() - r.reservedAfter(), r.referenceType(), r.referenceId(), r.actorId(),
                r.note(), r.createdAt());
    }

    public record Page(List<StockMovementResponse> items, long total, int page, int size) {
    }
}
