package com.product_service.application.shop.result;

public record BusinessInfoResult(
        String ownerName,
        String businessLicenseNumber,
        String licenseImageUrl,
        String taxCode,
        String bankName,
        String bankAccountNumber,
        String bankAccountName
) {
}
