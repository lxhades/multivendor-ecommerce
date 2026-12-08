package com.payment_service.application.port;

import com.payment_service.domain.model.PaymentProvider;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Cổng thanh toán bên ngoài. */
public interface PaymentGateway {
    PaymentProvider provider();

    /** Địa chỉ đưa trình duyệt của khách tới. */
    String paymentUrl(UUID attemptId, long amount, Instant expiresAt);

    /** Kiểm chữ ký rồi đọc kết quả; ném PAYMENT_CALLBACK_INVALID nếu không hợp lệ. */
    Result verify(Map<String, String> parameters);

    record Result(UUID attemptId, boolean success, String providerReference, long amount) {}
}
