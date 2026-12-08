package com.product_service.application.shop.result;

import com.product_service.domain.model.enumtype.ShopStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ShopResult(
        UUID id,
        UUID sellerId,
        String name,
        String slug,
        String logoUrl,
        String bannerUrl,
        String description,
        String address,
        String bankDetails,
        ShopStatus status,
        BigDecimal ratingAvg,
        long ratingCount,
        long productCount,
        BusinessInfoResult business,
        String rejectionReason,
        String statusReason,
        UUID reviewedBy,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
}