package com.order_service.application.settlement.dto;

import java.time.Instant;
import java.util.UUID;

public record CommissionRateView(int commissionBps, UUID updatedBy, Instant updatedAt) {
}
