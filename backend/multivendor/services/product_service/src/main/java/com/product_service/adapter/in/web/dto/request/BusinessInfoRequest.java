package com.product_service.adapter.in.web.dto.request;

import com.product_service.application.shop.command.BusinessInfoCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BusinessInfoRequest(

        @NotBlank(message = "Tên chủ cửa hàng không được để trống")
        @Size(max = 100, message = "Tên chủ cửa hàng tối đa 100 ký tự")
        String ownerName,

        @NotBlank(message = "Số giấy phép kinh doanh không được để trống")
        @Size(max = 50, message = "Số giấy phép kinh doanh tối đa 50 ký tự")
        String businessLicenseNumber,

        @NotBlank(message = "Ảnh giấy phép kinh doanh không được để trống")
        @Size(max = 500, message = "Đường dẫn ảnh giấy phép quá dài")
        @Pattern(regexp = "^https?://\\S+$", message = "Đường dẫn ảnh giấy phép phải bắt đầu bằng http:// hoặc https://")
        String licenseImageUrl,

        @NotBlank(message = "Mã số thuế không được để trống")
        @Pattern(regexp = "^\\d{10}(-?\\d{3})?$", message = "Mã số thuế gồm 10 hoặc 13 chữ số")
        String taxCode,

        @NotBlank(message = "Tên ngân hàng không được để trống")
        @Size(max = 100, message = "Tên ngân hàng tối đa 100 ký tự")
        String bankName,

        @NotBlank(message = "Số tài khoản không được để trống")
        @Pattern(regexp = "^\\d{6,30}$", message = "Số tài khoản chỉ gồm chữ số (6 đến 30 số)")
        String bankAccountNumber,

        @NotBlank(message = "Tên chủ tài khoản không được để trống")
        @Size(max = 100, message = "Tên chủ tài khoản tối đa 100 ký tự")
        String bankAccountName
) {
    public BusinessInfoCommand toCommand() {
        return new BusinessInfoCommand(ownerName, businessLicenseNumber, licenseImageUrl, taxCode,
                bankName, bankAccountNumber, bankAccountName);
    }
}
