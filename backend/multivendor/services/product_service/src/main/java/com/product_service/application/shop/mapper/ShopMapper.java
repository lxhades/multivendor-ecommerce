package com.product_service.application.shop.mapper;

import com.product_service.application.shop.result.BusinessInfoResult;
import com.product_service.application.shop.result.ShopResult;
import com.product_service.domain.model.aggregate.Shop;
import com.product_service.domain.model.vo.BusinessProfile;

public final class ShopMapper {

    private ShopMapper() {
    }

    private static BusinessInfoResult toBusinessResult(BusinessProfile b) {
        return b == null ? null : new BusinessInfoResult(b.ownerName(), b.businessLicenseNumber(),
                b.licenseImageUrl(), b.taxCode(), b.bankName(), b.bankAccountNumber(), b.bankAccountName());
    }

    public static ShopResult toResult(Shop s) {
        return new ShopResult(
                s.getId().value(),
                s.getSellerId().value(),
                s.getName(),
                s.getSlug().value(),
                s.getLogoUrl(),
                s.getBannerUrl(),
                s.getDescription(),
                s.getAddress(),
                s.getBankDetails(),
                s.getStatus(),
                s.getRating().average(),
                s.getRating().count(),
                s.getProductCount(),
                toBusinessResult(s.getBusiness()),
                s.getRejectionReason(),
                s.getStatusReason(),
                s.getReviewedBy(),
                s.getReviewedAt(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}