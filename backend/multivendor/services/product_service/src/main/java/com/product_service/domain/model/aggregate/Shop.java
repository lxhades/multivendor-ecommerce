package com.product_service.domain.model.aggregate;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.product_service.domain.model.enumtype.ShopStatus;
import com.product_service.domain.model.vo.BusinessProfile;
import com.product_service.domain.model.vo.RatingSummary;
import com.product_service.domain.model.vo.SellerId;
import com.product_service.domain.model.vo.ShopId;
import com.product_service.domain.model.vo.Slug;

import java.time.Instant;
import java.util.UUID;

import static com.product_service.domain.shared.Checks.*;

public final class Shop {

    private final ShopId id;
    private final SellerId sellerId;
    private String name;
    private Slug slug;
    private String logoUrl, bannerUrl, description, address, bankDetails;
    private ShopStatus status;
    private BusinessProfile business;
    private String rejectionReason;
    private String statusReason;
    private UUID reviewedBy;
    private Instant reviewedAt;
    private RatingSummary rating = RatingSummary.empty();
    private long productCount;
    private final Instant createdAt;
    private Instant updatedAt;


    public Shop(ShopId id, SellerId sellerId, String name, Slug slug, Instant now) {
        this.id = required(id, "id");
        this.sellerId = required(sellerId, "sellerId");
        this.name = text(name, "shop name", 200);
        this.slug = required(slug, "slug");
        createdAt = updatedAt = required(now, "now");
        // Shop mới phải được admin duyệt trước khi hoạt động.
        status = ShopStatus.PENDING;
    }


    public void assertOwner(SellerId actor) {

        rule(sellerId.equals(actor), "Seller does not own shop");
    }


    public void assertCanSell() {

        rule(status == ShopStatus.ACTIVE, "Shop is not active");
    }


    public void updateProfile(String name, Slug slug, String logoUrl, String bannerUrl,
                              String description, String address, String bankDetails, Instant now) {
        String checked = text(name, "shop name", 200);
        required(slug, "slug");
        required(now, "now");
        rule(bankDetails == null || bankDetails.length() <= 200, "Bank details too long");

        this.name = checked;
        this.slug = slug;
        this.logoUrl = logoUrl;
        this.bannerUrl = bannerUrl;
        this.description = description;
        this.address = address;
        this.bankDetails = bankDetails;
        updatedAt = now;
    }


    public void changeStatus(ShopStatus status, Instant now) {
        required(status, "status");
        required(now, "now");
        // PENDING/REJECTED chỉ đi qua đăng ký, duyệt, từ chối; không đổi tay để tránh lách duyệt.
        if (isAwaitingApproval(status) || isAwaitingApproval(this.status)) {
            throw new DomainException(ErrorCode.SHOP_STATUS_CHANGE_NOT_ALLOWED);
        }
        this.status = status;
        updatedAt = now;
    }

    /** Admin khóa, cấm (hủy tư cách bán) hoặc mở lại shop; khóa và cấm bắt buộc có lý do. */
    public void changeStatusByAdmin(UUID adminId, ShopStatus status, String reason, Instant now) {
        required(adminId, "adminId");
        required(status, "status");
        boolean restricting = status == ShopStatus.SUSPENDED || status == ShopStatus.BANNED;
        String checked = restricting || (reason != null && !reason.isBlank()) ? text(reason, "reason", 500) : null;
        changeStatus(status, now);
        statusReason = checked;
        reviewedBy = adminId;
        reviewedAt = now;
    }

    /** Seller nộp hoặc nộp lại hồ sơ đăng ký; shop trở về chờ duyệt. */
    public void submitRegistration(BusinessProfile business, Instant now) {
        required(business, "business");
        required(now, "now");
        if (!isAwaitingApproval(status)) {
            throw new DomainException(ErrorCode.SHOP_REGISTRATION_NOT_EDITABLE);
        }
        this.business = business;
        this.status = ShopStatus.PENDING;
        this.rejectionReason = null;
        this.statusReason = null;
        this.reviewedBy = null;
        this.reviewedAt = null;
        updatedAt = now;
    }

    public void approve(UUID adminId, String reason, Instant now) {
        required(adminId, "adminId");
        required(now, "now");
        String checked = text(reason, "reason", 500);
        assertPending();
        status = ShopStatus.ACTIVE;
        rejectionReason = null;
        statusReason = checked;
        reviewedBy = adminId;
        reviewedAt = now;
        updatedAt = now;
    }

    public void reject(UUID adminId, String reason, Instant now) {
        required(adminId, "adminId");
        required(now, "now");
        String checked = text(reason, "reason", 500);
        assertPending();
        status = ShopStatus.REJECTED;
        rejectionReason = checked;
        reviewedBy = adminId;
        reviewedAt = now;
        updatedAt = now;
    }

    /** Hiển thị công khai khi đã qua duyệt (kể cả shop tạm đóng, giữ hành vi cũ). */
    public boolean isPubliclyVisible() {
        return !isAwaitingApproval(status);
    }

    private void assertPending() {
        if (status != ShopStatus.PENDING) {
            throw new DomainException(ErrorCode.SHOP_NOT_PENDING);
        }
    }

    private static boolean isAwaitingApproval(ShopStatus status) {
        return status == ShopStatus.PENDING || status == ShopStatus.REJECTED;
    }


    public void replaceStatistics(RatingSummary rating, long productCount, Instant now) {
        required(rating, "rating");
        required(now, "now");
        rule(productCount >= 0, "Negative product count");

        this.rating = rating;
        this.productCount = productCount;
        updatedAt = now;
    }

    public ShopId getId() {
        return id;
    }

    public SellerId getSellerId() {
        return sellerId;
    }

    public String getName() {
        return name;
    }

    public Slug getSlug() {
        return slug;
    }

    public ShopStatus getStatus() {
        return status;
    }

    public BusinessProfile getBusiness() {
        return business;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public UUID getReviewedBy() {
        return reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public RatingSummary getRating() {
        return rating;
    }

    public long getProductCount() {
        return productCount;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getBankDetails() {
        return bankDetails;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }


    public String getStatusReason() {
        return statusReason;
    }

    public static Shop restore(ShopId id, SellerId sellerId, String name, Slug slug,
                               String logoUrl, String bannerUrl, String description, String address,
                               String bankDetails, ShopStatus status, RatingSummary rating,
                               long productCount, BusinessProfile business, String rejectionReason,
                               String statusReason, UUID reviewedBy, Instant reviewedAt,
                               Instant createdAt, Instant updatedAt) {
        Shop shop = new Shop(id, sellerId, name, slug, createdAt);
        shop.updateProfile(name, slug, logoUrl, bannerUrl, description, address, bankDetails, updatedAt);
        shop.status = required(status, "status");
        shop.rating = required(rating, "rating");
        rule(productCount >= 0, "Negative product count");
        shop.productCount = productCount;
        shop.business = business;
        shop.rejectionReason = rejectionReason;
        shop.statusReason = statusReason;
        shop.reviewedBy = reviewedBy;
        shop.reviewedAt = reviewedAt;
        return shop;
    }
}
