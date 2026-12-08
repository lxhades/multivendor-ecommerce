package com.inventory_service.application.stockmovement.usecase;

import com.inventory_service.application.stockmovement.dto.StockMovementResponse;
import com.inventory_service.application.stockmovement.port.StockMovementQueryPort;
import com.inventory_service.domain.model.enums.StockMovementType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class ListStockMovementsUseCase {

    public static final int MAX_PAGE_SIZE = 100;
    private static final Instant MIN = Instant.parse("1970-01-01T00:00:00Z");
    private static final Instant MAX = Instant.parse("9999-01-01T00:00:00Z");

    private final StockMovementQueryPort queryPort;

    public ListStockMovementsUseCase(StockMovementQueryPort queryPort) {
        this.queryPort = queryPort;
    }

    @Transactional(readOnly = true)
    public StockMovementResponse.Page byVariant(UUID variantId, StockMovementType type,
                                                Instant from, Instant to, int page, int size) {
        return search(new StockMovementQueryPort.Query(variantId, null, type, from, to, page, size));
    }

    @Transactional(readOnly = true)
    public StockMovementResponse.Page byShop(UUID shopId, StockMovementType type,
                                             Instant from, Instant to, int page, int size) {
        return search(new StockMovementQueryPort.Query(null, shopId, type, from, to, page, size));
    }

    private StockMovementResponse.Page search(StockMovementQueryPort.Query q) {
        if (q.variantId() == null && q.shopId() == null) {
            throw new IllegalArgumentException("Cần variantId hoặc shopId");
        }
        Instant from = q.from() == null ? MIN : q.from();
        Instant to = q.to() == null ? MAX : q.to();
        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("Khoảng thời gian không hợp lệ: from phải trước to");
        }
        int page = Math.max(q.page(), 0);
        int size = Math.min(Math.max(q.size(), 1), MAX_PAGE_SIZE);

        var result = queryPort.search(new StockMovementQueryPort.Query(
                q.variantId(), q.shopId(), q.type(), from, to, page, size));
        return new StockMovementResponse.Page(
                result.items().stream().map(StockMovementResponse::from).toList(),
                result.total(), page, size);
    }
}
