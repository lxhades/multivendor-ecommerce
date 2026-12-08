package com.order_service.application.settlement.port;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Nguồn đơn đã giao chưa quyết toán. Đọc thẳng từ bảng orders, không tải aggregate. */
public interface SettlementSourcePort {

    record DeliveredOrder(UUID orderId, long amount, Instant deliveredAt) {
    }

    /** Shop có đơn DELIVERED giao trước {@code until} mà chưa nằm trong bảng quyết toán nào. */
    List<UUID> shopsWithUnsettledOrders(Instant until);

    /** Các đơn đó của một shop, tiền hàng không gồm phí ship; cũ nhất trước. */
    List<DeliveredOrder> unsettledOrders(UUID shopId, Instant until);
}
