package com.product_service.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApproveShopRequest(
        @NotBlank(message = "Lý do duyệt không được để trống")
        @Size(max = 500, message = "Lý do duyệt tối đa 500 ký tự")
        String reason
) {
}
