package com.payment_service.application.usecase;

import com.payment_service.domain.model.Payment;
import com.payment_service.domain.model.PaymentAttempt;

import java.time.Instant;
import java.util.UUID;

public record PaymentView(UUID checkoutId, long amount, String provider, String status, boolean lastAttemptFailed,
                          Instant expiresAt, Instant paidAt) {
    public static PaymentView from(Payment payment) {
        var attempts = payment.attempts();
        boolean failed = !attempts.isEmpty()
                && attempts.get(attempts.size() - 1).status() == PaymentAttempt.Status.FAILED;
        return new PaymentView(payment.checkoutId(), payment.amount(), payment.provider().name(), payment.status().name(),
                failed, payment.expiresAt(), payment.paidAt());
    }
}
