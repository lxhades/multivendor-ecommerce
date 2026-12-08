package com.payment_service.application.port;

import java.util.UUID;

public interface PaymentEventPort {
    void paymentSucceeded(UUID checkoutId, long amount);
    void paymentRefunded(UUID checkoutId, UUID orderId, long amount);
}
