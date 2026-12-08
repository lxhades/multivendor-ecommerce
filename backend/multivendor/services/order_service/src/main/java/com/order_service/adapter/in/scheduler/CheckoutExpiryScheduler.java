package com.order_service.adapter.in.scheduler;

import com.order_service.application.checkout.usecase.ExpireOverdueCheckoutsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Định kỳ hết hạn các checkout quá hạn và nhả hàng đã giữ (xem saga-checkout-fulfillment.md). */
@Component
public class CheckoutExpiryScheduler {
    private static final Logger log = LoggerFactory.getLogger(CheckoutExpiryScheduler.class);

    private final ExpireOverdueCheckoutsUseCase expireOverdueCheckouts;
    private final int batchSize;

    public CheckoutExpiryScheduler(
            ExpireOverdueCheckoutsUseCase expireOverdueCheckouts,
            @Value("${order.checkout.expiry-batch-size:50}") int batchSize) {
        this.expireOverdueCheckouts = expireOverdueCheckouts;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${order.checkout.expiry-poll-ms:30000}")
    public void expireOverdueCheckouts() {
        int expired = expireOverdueCheckouts.execute(batchSize);
        if (expired > 0) {
            log.info("Đã hết hạn {} checkout quá hạn", expired);
        }
    }
}
