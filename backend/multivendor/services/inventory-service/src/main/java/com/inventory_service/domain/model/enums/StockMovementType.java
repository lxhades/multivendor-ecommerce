package com.inventory_service.domain.model.enums;

/**
 * INBOUND: nhập kho. OUTBOUND: xuất kho khi đơn giao thành công (trừ tồn thực).
 * ADJUSTMENT: seller chỉnh tồn về số mới. RESERVE/RELEASE: giữ và nhả hàng cho đơn, chỉ đổi số lượng đã giữ.
 */
public enum StockMovementType {
    INBOUND, OUTBOUND, ADJUSTMENT, RESERVE, RELEASE
}
