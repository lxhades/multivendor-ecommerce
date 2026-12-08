package com.order_service.application.settlement.dto;

import com.order_service.domain.model.enums.SettlementStatus;

import java.util.Map;

/** Tổng hợp một tháng trên toàn sàn; {@code commissionAmount} là doanh thu hoa hồng của nền tảng. */
public record PeriodSummary(
        String period,
        long settlementCount,
        long orderCount,
        long grossAmount,
        long commissionAmount,
        long netAmount,
        long paidNetAmount,
        Map<SettlementStatus, Long> countByStatus
) {
}
