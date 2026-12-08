package com.order_service.application.settlement.port;

import com.order_service.application.settlement.dto.CommissionRateView;

import java.time.Instant;
import java.util.UUID;

public interface CommissionRatePort {

    CommissionRateView current();

    void update(int commissionBps, UUID adminId, Instant now);
}
