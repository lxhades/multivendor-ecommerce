package com.order_service.domain.model.aggregate;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.domain.model.entity.SettlementItem;
import com.order_service.domain.model.enums.SettlementStatus;
import com.order_service.domain.model.vo.PayeeSnapshot;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Bảng quyết toán doanh thu một shop trong một tháng. Số liệu bất biến sau khi tạo; chỉ trạng thái đổi:
 * PENDING_REVIEW → APPROVED → PAID, hoặc tạm giữ (ON_HOLD) rồi trả về PENDING_REVIEW.
 * Danh sách đơn nằm riêng ({@link SettlementItem}) để aggregate không phải tải hàng nghìn dòng.
 */
public final class MonthlySettlement {

    public static final int MAX_COMMISSION_BPS = 5000;

    private final UUID id;
    private final UUID shopId;
    private final YearMonth period;
    private final int orderCount;
    private final long grossAmount;
    private final int commissionBps;
    private final long commissionAmount;
    private final long netAmount;

    private SettlementStatus status;
    private PayeeSnapshot payee;
    private String holdReason;
    private UUID reviewedBy;
    private Instant reviewedAt;
    private String transferReference;
    private UUID paidBy;
    private Instant paidAt;
    private final Instant createdAt;
    private Instant updatedAt;
    private final Long version;

    private MonthlySettlement(UUID id, UUID shopId, YearMonth period, int orderCount, long grossAmount,
                              int commissionBps, long commissionAmount, long netAmount,
                              SettlementStatus status, Instant createdAt, Instant updatedAt, Long version) {
        this.id = Objects.requireNonNull(id);
        this.shopId = Objects.requireNonNull(shopId);
        this.period = Objects.requireNonNull(period);
        if (orderCount <= 0 || grossAmount <= 0) {
            throw new IllegalArgumentException("Bảng quyết toán phải có ít nhất một đơn và doanh thu dương");
        }
        if (commissionBps < 0 || commissionBps > MAX_COMMISSION_BPS) {
            throw new DomainException(ErrorCode.INVALID_COMMISSION_RATE);
        }
        if (commissionAmount < 0 || commissionAmount > grossAmount || netAmount != grossAmount - commissionAmount) {
            throw new IllegalArgumentException("Số tiền quyết toán không khớp");
        }
        this.orderCount = orderCount;
        this.grossAmount = grossAmount;
        this.commissionBps = commissionBps;
        this.commissionAmount = commissionAmount;
        this.netAmount = netAmount;
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.version = version;
    }

    /** Tạo bảng từ các đơn đã giao; hoa hồng làm tròn nửa lên theo đồng. */
    public static MonthlySettlement create(UUID id, UUID shopId, YearMonth period,
                                           List<SettlementItem> items, int commissionBps, Instant now) {
        Objects.requireNonNull(items);
        long gross = 0;
        for (SettlementItem item : items) {
            gross = Math.addExact(gross, item.amount());
        }
        long commission = commission(gross, commissionBps);
        return new MonthlySettlement(id, shopId, period, items.size(), gross, commissionBps,
                commission, gross - commission, SettlementStatus.PENDING_REVIEW, now, now, null);
    }

    public static long commission(long gross, int commissionBps) {
        if (commissionBps < 0 || commissionBps > MAX_COMMISSION_BPS) {
            throw new DomainException(ErrorCode.INVALID_COMMISSION_RATE);
        }
        return BigDecimal.valueOf(gross)
                .multiply(BigDecimal.valueOf(commissionBps))
                .divide(BigDecimal.valueOf(10_000), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    public static MonthlySettlement restore(UUID id, UUID shopId, YearMonth period, int orderCount,
                                            long grossAmount, int commissionBps, long commissionAmount,
                                            long netAmount, SettlementStatus status, PayeeSnapshot payee,
                                            String holdReason, UUID reviewedBy, Instant reviewedAt,
                                            String transferReference, UUID paidBy, Instant paidAt,
                                            Instant createdAt, Instant updatedAt, Long version) {
        MonthlySettlement s = new MonthlySettlement(id, shopId, period, orderCount, grossAmount, commissionBps,
                commissionAmount, netAmount, status, createdAt, updatedAt, Objects.requireNonNull(version));
        s.payee = payee;
        s.holdReason = holdReason;
        s.reviewedBy = reviewedBy;
        s.reviewedAt = reviewedAt;
        s.transferReference = transferReference;
        s.paidBy = paidBy;
        s.paidAt = paidAt;
        return s;
    }

    /** Admin duyệt số liệu và chụp thông tin người nhận. */
    public void approve(UUID adminId, PayeeSnapshot payee, Instant now) {
        requireStatus(SettlementStatus.PENDING_REVIEW);
        this.payee = Objects.requireNonNull(payee);
        this.reviewedBy = Objects.requireNonNull(adminId);
        this.reviewedAt = Objects.requireNonNull(now);
        this.holdReason = null;
        this.status = SettlementStatus.APPROVED;
        this.updatedAt = now;
    }

    /** Tạm giữ khi có tranh chấp; áp dụng cho bảng chưa chi trả. */
    public void hold(UUID adminId, String reason, Instant now) {
        if (status != SettlementStatus.PENDING_REVIEW && status != SettlementStatus.APPROVED) {
            throw new DomainException(ErrorCode.SETTLEMENT_INVALID_STATE);
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Lý do tạm giữ không được để trống");
        }
        if (reason.length() > 500) {
            throw new IllegalArgumentException("Lý do tạm giữ tối đa 500 ký tự");
        }
        this.holdReason = reason.strip();
        this.reviewedBy = Objects.requireNonNull(adminId);
        this.reviewedAt = Objects.requireNonNull(now);
        this.payee = null;
        this.status = SettlementStatus.ON_HOLD;
        this.updatedAt = now;
    }

    /** Gỡ tạm giữ, quay lại chờ duyệt (phải duyệt lại và chụp lại thông tin người nhận). */
    public void release(Instant now) {
        requireStatus(SettlementStatus.ON_HOLD);
        this.status = SettlementStatus.PENDING_REVIEW;
        this.updatedAt = Objects.requireNonNull(now);
    }

    public void markPaid(UUID adminId, String transferReference, Instant now) {
        requireStatus(SettlementStatus.APPROVED);
        if (transferReference == null || transferReference.isBlank()) {
            throw new IllegalArgumentException("Mã giao dịch chuyển khoản không được để trống");
        }
        if (transferReference.length() > 100) {
            throw new IllegalArgumentException("Mã giao dịch tối đa 100 ký tự");
        }
        this.transferReference = transferReference.strip();
        this.paidBy = Objects.requireNonNull(adminId);
        this.paidAt = Objects.requireNonNull(now);
        this.status = SettlementStatus.PAID;
        this.updatedAt = now;
    }

    private void requireStatus(SettlementStatus expected) {
        if (status != expected) {
            throw new DomainException(ErrorCode.SETTLEMENT_INVALID_STATE);
        }
    }

    public UUID getId() { return id; }
    public UUID getShopId() { return shopId; }
    public YearMonth getPeriod() { return period; }
    public int getOrderCount() { return orderCount; }
    public long getGrossAmount() { return grossAmount; }
    public int getCommissionBps() { return commissionBps; }
    public long getCommissionAmount() { return commissionAmount; }
    public long getNetAmount() { return netAmount; }
    public SettlementStatus getStatus() { return status; }
    public PayeeSnapshot getPayee() { return payee; }
    public String getHoldReason() { return holdReason; }
    public UUID getReviewedBy() { return reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public String getTransferReference() { return transferReference; }
    public UUID getPaidBy() { return paidBy; }
    public Instant getPaidAt() { return paidAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}
