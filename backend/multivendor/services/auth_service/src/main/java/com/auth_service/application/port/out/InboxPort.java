package com.auth_service.application.port.out;

import java.util.UUID;

/** Chống xử lý lặp event Kafka (at-least-once). */
public interface InboxPort {

    /** @return true nếu lần đầu thấy event này; false nếu đã xử lý trước đó. */
    boolean tryClaim(String consumerName, UUID eventId, String eventType);
}
