package com.order_service.application.settlement.dto;

import java.time.Instant;
import java.util.UUID;

public record SettlementItemView(UUID orderId, long amount, Instant deliveredAt) {
}
