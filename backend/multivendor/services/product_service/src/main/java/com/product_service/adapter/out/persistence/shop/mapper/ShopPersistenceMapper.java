package com.product_service.adapter.out.persistence.shop.mapper;

import com.product_service.adapter.out.persistence.shop.entity.ShopJpaEntity;
import com.product_service.domain.model.aggregate.Shop;
import com.product_service.domain.model.vo.BusinessProfile;
import com.product_service.domain.model.vo.RatingSummary;
import com.product_service.domain.model.vo.SellerId;
import com.product_service.domain.model.vo.ShopId;
import com.product_service.domain.model.vo.Slug;

public final class ShopPersistenceMapper {
    private ShopPersistenceMapper() {
    }

    public static ShopJpaEntity toEntity(Shop s) {
        ShopJpaEntity e = new ShopJpaEntity();
        e.setId(s.getId().value());
        e.setSellerId(s.getSellerId().value());
        e.setName(s.getName());
        e.setSlug(s.getSlug().value());
        e.setLogoUrl(s.getLogoUrl());
        e.setBannerUrl(s.getBannerUrl());
        e.setDescription(s.getDescription());
        e.setAddress(s.getAddress());
        e.setBankDetails(s.getBankDetails());
        e.setRatingAvg(s.getRating().average());
        e.setRatingCount(s.getRating().count());
        e.setProductCount(s.getProductCount());
        e.setStatus(s.getStatus());
        BusinessProfile b = s.getBusiness();
        if (b != null) {
            e.setOwnerName(b.ownerName());
            e.setBusinessLicenseNumber(b.businessLicenseNumber());
            e.setLicenseImageUrl(b.licenseImageUrl());
            e.setTaxCode(b.taxCode());
            e.setBankName(b.bankName());
            e.setBankAccountNumber(b.bankAccountNumber());
            e.setBankAccountName(b.bankAccountName());
        }
        e.setRejectionReason(s.getRejectionReason());
        e.setStatusReason(s.getStatusReason());
        e.setReviewedBy(s.getReviewedBy());
        e.setReviewedAt(s.getReviewedAt());
        e.setCreatedAt(s.getCreatedAt());
        e.setUpdatedAt(s.getUpdatedAt());
        return e;
    }

    public static Shop toDomain(ShopJpaEntity e) {
        // Shop tạo trước tính năng đăng ký không có hồ sơ kinh doanh.
        BusinessProfile business = e.getTaxCode() == null ? null : new BusinessProfile(
                e.getOwnerName(), e.getBusinessLicenseNumber(), e.getLicenseImageUrl(), e.getTaxCode(),
                e.getBankName(), e.getBankAccountNumber(), e.getBankAccountName());
        return Shop.restore(new ShopId(e.getId()), new SellerId(e.getSellerId()), e.getName(),
                new Slug(e.getSlug()), e.getLogoUrl(), e.getBannerUrl(), e.getDescription(),
                e.getAddress(), e.getBankDetails(), e.getStatus(),
                new RatingSummary(e.getRatingAvg(), e.getRatingCount()), e.getProductCount(),
                business, e.getRejectionReason(), e.getStatusReason(), e.getReviewedBy(), e.getReviewedAt(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
