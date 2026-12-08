package com.inventory_service.domain.model.enums;

public enum StockMovementReference {
    /** Thao tác tay của seller hoặc admin. */
    MANUAL,
    /** Phát sinh từ đơn hàng; {@code referenceId} là mã đơn. */
    ORDER
}
