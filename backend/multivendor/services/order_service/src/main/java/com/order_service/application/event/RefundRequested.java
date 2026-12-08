package com.order_service.application.event;

import java.util.UUID;

public record RefundRequested(UUID eventId, String eventType, UUID checkoutId, UUID orderId, long amount,
                              String reason) {
    public static final String EVENT_TYPE = "RefundRequested";
}
