package com.order_service.domain.model.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Một đơn đã giao được tính vào bảng quyết toán. {@code amount} là tiền hàng, không gồm phí ship. */
public record SettlementItem(UUID orderId, long amount, Instant deliveredAt) {
    public SettlementItem {
        Objects.requireNonNull(orderId);
        Objects.requireNonNull(deliveredAt);
        if (amount < 0) {
            throw new IllegalArgumentException("Số tiền đơn hàng không được âm");
        }
    }
}
