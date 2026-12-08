package com.payment_service.application.usecase;

import com.payment_service.domain.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class ExpirePaymentUseCase {
    private final PaymentRepository payments;
    private final Clock clock;

    public ExpirePaymentUseCase(PaymentRepository payments, Clock clock) {
        this.payments = payments;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<UUID> overdue(int limit) {
        return payments.findOverdueCheckoutIds(clock.instant(), limit);
    }

    @Transactional
    public void expire(UUID checkoutId) {
        payments.findByCheckoutId(checkoutId).ifPresent(payment -> {
            if (payment.expire(clock.instant())) {
                payments.save(payment);
            }
        });
    }
}
