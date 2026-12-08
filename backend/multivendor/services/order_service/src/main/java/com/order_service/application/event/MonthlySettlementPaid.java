package com.order_service.application.event;

import java.time.Instant;
import java.util.UUID;

/** Báo seller đã được chi trả doanh thu tháng. Consumer: auth_service gửi email. */
public record MonthlySettlementPaid(
        UUID eventId,
        String eventType,
        UUID settlementId,
        UUID shopId,
        UUID sellerId,
        String shopName,
        String period,
        int orderCount,
        long grossAmount,
        long commissionAmount,
        long netAmount,
        String transferReference,
        Instant paidAt
) {
    public static final String EVENT_TYPE = "MonthlySettlementPaid";
}
