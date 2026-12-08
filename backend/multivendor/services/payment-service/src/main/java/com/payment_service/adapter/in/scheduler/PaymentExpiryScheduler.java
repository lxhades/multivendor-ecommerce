package com.payment_service.adapter.in.scheduler;

import com.payment_service.application.usecase.ExpirePaymentUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class PaymentExpiryScheduler {
    private static final Logger log = LoggerFactory.getLogger(PaymentExpiryScheduler.class);
    private final ExpirePaymentUseCase useCase;

    PaymentExpiryScheduler(ExpirePaymentUseCase useCase) {
        this.useCase = useCase;
    }

    @Scheduled(fixedDelayString = "${payment.expiry-poll-ms:30000}")
    void expireOverdue() {
        for (var checkoutId : useCase.overdue(50)) {
            try {
                useCase.expire(checkoutId);
            } catch (RuntimeException ex) {
                log.warn("Chưa hết hạn được giao dịch của checkout {}", checkoutId, ex);
            }
        }
    }
}
