package com.inventory_service.application.stockmovement.port;

import com.inventory_service.domain.model.enums.StockMovementType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Cổng đọc lịch sử kho (mới nhất trước). {@code variantId} hoặc {@code shopId} phải có ít nhất một. */
public interface StockMovementQueryPort {

    record Query(UUID variantId, UUID shopId, StockMovementType type,
                 Instant from, Instant to, int page, int size) {
    }

    record Row(UUID id, UUID inventoryId, UUID variantId, UUID productId, UUID shopId,
               StockMovementType type, long onHandDelta, long reservedDelta,
               long onHandAfter, long reservedAfter,
               String referenceType, UUID referenceId, UUID actorId, String note, Instant createdAt) {
    }

    record Result(List<Row> items, long total) {
    }

    Result search(Query query);
}
