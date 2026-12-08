package com.order_service.application.report.port;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface BestSellerQueryPort {
    /** Sản phẩm bán nhiều nhất trong các đơn tạo từ {@code since}, nhiều trước. */
    List<BestSeller> topSince(Instant since, int limit);

    record BestSeller(UUID productId, long soldQuantity) {}
}
