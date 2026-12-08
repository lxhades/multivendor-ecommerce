package com.order_service.application.event;

import java.util.UUID;

public record PaymentRequested(UUID eventId, String eventType, UUID checkoutId, UUID buyerId, long amount,
                               String method, String expiresAt) {
    public static final String EVENT_TYPE = "PaymentRequested";
}
