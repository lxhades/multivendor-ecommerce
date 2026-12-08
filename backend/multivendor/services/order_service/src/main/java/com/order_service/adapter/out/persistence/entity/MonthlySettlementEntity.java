package com.order_service.adapter.out.persistence.entity;

import com.order_service.domain.model.enums.SettlementStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "monthly_settlements")
@Getter
@Setter
@NoArgsConstructor
public class MonthlySettlementEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "shop_id", nullable = false, updatable = false)
    private UUID shopId;

    @Column(name = "period", nullable = false, updatable = false, length = 7)
    private String period;

    @Column(name = "order_count", nullable = false, updatable = false)
    private int orderCount;

    @Column(name = "gross_amount", nullable = false, updatable = false)
    private long grossAmount;

    @Column(name = "commission_bps", nullable = false, updatable = false)
    private int commissionBps;

    @Column(name = "commission_amount", nullable = false, updatable = false)
    private long commissionAmount;

    @Column(name = "net_amount", nullable = false, updatable = false)
    private long netAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SettlementStatus status;

    @Column(name = "seller_id")
    private UUID sellerId;

    @Column(name = "shop_name", length = 200)
    private String shopName;

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "bank_account_number", length = 30)
    private String bankAccountNumber;

    @Column(name = "bank_account_name", length = 100)
    private String bankAccountName;

    @Column(name = "hold_reason", length = 500)
    private String holdReason;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "transfer_reference", length = 100)
    private String transferReference;

    @Column(name = "paid_by")
    private UUID paidBy;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
