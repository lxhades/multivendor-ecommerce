package com.product_service.domain.model.vo;

import static com.product_service.domain.shared.Checks.rule;
import static com.product_service.domain.shared.Checks.text;

/** Hồ sơ kinh doanh seller phải nộp khi đăng ký gian hàng. Địa chỉ nằm ở {@code Shop.address}. */
public record BusinessProfile(
        String ownerName,
        String businessLicenseNumber,
        String licenseImageUrl,
        String taxCode,
        String bankName,
        String bankAccountNumber,
        String bankAccountName
) {
    public BusinessProfile {
        ownerName = text(ownerName, "Owner name", 100);
        businessLicenseNumber = text(businessLicenseNumber, "Business license number", 50);
        licenseImageUrl = text(licenseImageUrl, "License image url", 500);
        rule(licenseImageUrl.matches("^https?://\\S+$"), "License image url must be http(s)");
        taxCode = text(taxCode, "Tax code", 20);
        rule(taxCode.matches("^\\d{10}(-?\\d{3})?$"), "Tax code must be 10 or 13 digits");
        bankName = text(bankName, "Bank name", 100);
        bankAccountNumber = text(bankAccountNumber, "Bank account number", 30);
        rule(bankAccountNumber.matches("^\\d{6,30}$"), "Bank account number must be digits");
        bankAccountName = text(bankAccountName, "Bank account name", 100);
    }
}
