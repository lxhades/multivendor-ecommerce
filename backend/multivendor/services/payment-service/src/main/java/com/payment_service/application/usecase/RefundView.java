package com.payment_service.application.usecase;

import com.payment_service.domain.model.Refund;

import java.time.Instant;
import java.util.UUID;

public record RefundView(UUID id, UUID checkoutId, UUID orderId, UUID buyerId, long amount, String reason, String status,
                         String transferReference, Instant createdAt, Instant completedAt) {
    public static RefundView from(Refund refund) {
        return new RefundView(refund.id(), refund.checkoutId(), refund.orderId(), refund.buyerId(), refund.amount(),
                refund.reason(), refund.status().name(), refund.transferReference(), refund.createdAt(),
                refund.completedAt());
    }
}
