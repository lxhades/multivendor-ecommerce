package com.product_service.adapter.out.persistence.shop.entity;

import com.product_service.domain.model.enumtype.ShopStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shops", uniqueConstraints = @UniqueConstraint(name = "uk_shops_slug", columnNames = "slug"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShopJpaEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "seller_id", nullable = false)
    private UUID sellerId;
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    @Column(name = "slug", nullable = false, length = 220)
    private String slug;
    @Column(name = "logo_url", columnDefinition = "text")
    private String logoUrl;
    @Column(name = "banner_url", columnDefinition = "text")
    private String bannerUrl;
    @Column(name = "description", columnDefinition = "text")
    private String description;
    @Column(name = "address", columnDefinition = "text")
    private String address;
    @Column(name = "bank_details", length = 200)
    private String bankDetails;
    @Column(name = "rating_avg", nullable = false, precision = 3, scale = 2)
    private BigDecimal ratingAvg;
    @Column(name = "rating_count", nullable = false)
    private long ratingCount;
    @Column(name = "product_count", nullable = false)
    private long productCount;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ShopStatus status;
    @Column(name = "owner_name", length = 100)
    private String ownerName;
    @Column(name = "business_license_number", length = 50)
    private String businessLicenseNumber;
    @Column(name = "license_image_url", length = 500)
    private String licenseImageUrl;
    @Column(name = "tax_code", length = 20)
    private String taxCode;
    @Column(name = "bank_name", length = 100)
    private String bankName;
    @Column(name = "bank_account_number", length = 30)
    private String bankAccountNumber;
    @Column(name = "bank_account_name", length = 100)
    private String bankAccountName;
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "status_reason", length = 500)
    private String statusReason;
    @Column(name = "reviewed_by")
    private UUID reviewedBy;
    @Column(name = "reviewed_at")
    private Instant reviewedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
