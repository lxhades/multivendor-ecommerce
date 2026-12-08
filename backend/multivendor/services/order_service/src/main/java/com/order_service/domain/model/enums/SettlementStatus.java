package com.order_service.domain.model.enums;

/**
 * PENDING_REVIEW: hệ thống vừa tạo, chờ admin duyệt. APPROVED: admin đã duyệt số liệu, chờ chuyển tiền.
 * ON_HOLD: admin tạm giữ (tranh chấp). PAID: đã chi trả.
 */
public enum SettlementStatus {
    PENDING_REVIEW, APPROVED, ON_HOLD, PAID
}
