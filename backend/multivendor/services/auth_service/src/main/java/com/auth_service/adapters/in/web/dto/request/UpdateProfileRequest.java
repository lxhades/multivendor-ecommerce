package com.auth_service.adapters.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Tên không được để trống")
        @Size(max = 100, message = "Tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại không hợp lệ (VD: 0912345678)")
        String phone,

        @Size(max = 500, message = "Đường dẫn ảnh đại diện quá dài")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Đường dẫn ảnh đại diện phải bắt đầu bằng http:// hoặc https://")
        String avatarUrl
) {
    public UpdateProfileRequest {
        fullName = fullName == null ? null : fullName.trim();
        phone = phone == null ? null : phone.trim();
        avatarUrl = avatarUrl == null ? null : avatarUrl.trim();
    }
}
