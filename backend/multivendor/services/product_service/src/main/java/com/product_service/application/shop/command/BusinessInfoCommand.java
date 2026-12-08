package com.product_service.application.shop.command;

public record BusinessInfoCommand(
        String ownerName,
        String businessLicenseNumber,
        String licenseImageUrl,
        String taxCode,
        String bankName,
        String bankAccountNumber,
        String bankAccountName
) {
}
