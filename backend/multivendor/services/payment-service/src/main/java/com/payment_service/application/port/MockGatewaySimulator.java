package com.payment_service.application.port;

import java.util.Map;
import java.util.UUID;

/** Phần "trang của cổng" mà chỉ cổng giả lập mới cần. */
public interface MockGatewaySimulator {
    Request read(Map<String, String> parameters);

    String callbackUrl(UUID attemptId, long amount, boolean success);

    record Request(UUID attemptId, long amount) {}
}
