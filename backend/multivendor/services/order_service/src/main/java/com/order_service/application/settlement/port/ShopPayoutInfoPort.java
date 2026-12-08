package com.order_service.application.settlement.port;

import java.util.UUID;

/** Lấy thông tin chi trả của shop từ product_service (HTTP đọc, ADR 0002). */
public interface ShopPayoutInfoPort {

    record ShopPayoutInfo(UUID sellerId, String shopName, String bankName,
                          String bankAccountNumber, String bankAccountName) {
    }

    /** Ném exception nếu không lấy được; use case đổi sang lỗi nghiệp vụ. */
    ShopPayoutInfo fetch(UUID shopId);
}
