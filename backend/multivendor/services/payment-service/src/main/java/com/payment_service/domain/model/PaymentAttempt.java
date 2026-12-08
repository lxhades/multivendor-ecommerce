package com.payment_service.domain.model;

import java.time.Instant;
import java.util.UUID;

/** Một lần đưa khách sang cổng thanh toán; id là mã giao dịch gửi cho cổng. */
public record PaymentAttempt(UUID id, Status status, String providerReference, Instant createdAt, Instant completedAt) {
    public enum Status { CREATED, SUCCEEDED, FAILED }
}
