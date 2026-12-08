package com.order_service.application.settlement.dto;

import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.model.enums.SettlementStatus;
import com.order_service.domain.model.vo.PayeeSnapshot;

import java.time.Instant;
import java.util.UUID;

/** Bảng quyết toán tháng của một shop. Các trường người nhận chỉ có sau khi admin duyệt. */
public record SettlementView(
        UUID id,
        UUID shopId,
        String period,
        int orderCount,
        long grossAmount,
        int commissionBps,
        long commissionAmount,
        long netAmount,
        SettlementStatus status,
        UUID sellerId,
        String shopName,
        String bankName,
        String bankAccountNumber,
        String bankAccountName,
        String holdReason,
        UUID reviewedBy,
        Instant reviewedAt,
        String transferReference,
        UUID paidBy,
        Instant paidAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static SettlementView from(MonthlySettlement s) {
        PayeeSnapshot p = s.getPayee();
        return new SettlementView(s.getId(), s.getShopId(), s.getPeriod().toString(), s.getOrderCount(),
                s.getGrossAmount(), s.getCommissionBps(), s.getCommissionAmount(), s.getNetAmount(), s.getStatus(),
                p == null ? null : p.sellerId(), p == null ? null : p.shopName(),
                p == null ? null : p.bankName(), p == null ? null : p.bankAccountNumber(),
                p == null ? null : p.bankAccountName(),
                s.getHoldReason(), s.getReviewedBy(), s.getReviewedAt(), s.getTransferReference(),
                s.getPaidBy(), s.getPaidAt(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
