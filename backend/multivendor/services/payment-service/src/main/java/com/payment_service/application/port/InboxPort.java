package com.payment_service.application.port;

import java.util.UUID;

public interface InboxPort {
    /** Trả về false nếu sự kiện đã được xử lý. */
    boolean tryClaim(String consumerName, UUID eventId, String eventType);
}
