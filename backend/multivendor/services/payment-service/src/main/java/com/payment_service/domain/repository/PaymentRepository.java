package com.payment_service.domain.repository;

import com.payment_service.domain.model.Payment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findByCheckoutId(UUID checkoutId);
    Optional<Payment> findByAttemptId(UUID attemptId);
    List<UUID> findOverdueCheckoutIds(Instant now, int limit);
}
