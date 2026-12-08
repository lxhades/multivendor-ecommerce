package com.order_service.domain.model.vo;

import java.util.Objects;
import java.util.UUID;

/** Người nhận tiền, chụp lại lúc admin duyệt để đối chiếu dù shop đổi thông tin sau đó. */
public record PayeeSnapshot(
        UUID sellerId,
        String shopName,
        String bankName,
        String bankAccountNumber,
        String bankAccountName
) {
    public PayeeSnapshot {
        Objects.requireNonNull(sellerId, "Mã chủ shop không được để trống");
        requireText(shopName, "Tên shop");
        requireText(bankName, "Tên ngân hàng");
        requireText(bankAccountNumber, "Số tài khoản");
        requireText(bankAccountName, "Tên chủ tài khoản");
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống");
        }
    }
}
