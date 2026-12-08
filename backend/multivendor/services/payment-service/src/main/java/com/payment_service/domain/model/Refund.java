package com.payment_service.domain.model;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;

import java.time.Instant;
import java.util.UUID;

/** Yêu cầu hoàn tiền. Admin chuyển tiền ngoài hệ thống rồi xác nhận kèm mã giao dịch. */
public final class Refund {
    private final UUID id;
    private final UUID paymentId;
    private final UUID checkoutId;
    private final UUID orderId;
    private final UUID buyerId;
    private final String sourceKey;
    private final long amount;
    private final String reason;
    private final Instant createdAt;
    private final Long version;
    private RefundStatus status;
    private String transferReference;
    private UUID completedBy;
    private Instant completedAt;

    private Refund(UUID id, UUID paymentId, UUID checkoutId, UUID orderId, UUID buyerId, String sourceKey, long amount,
                   String reason, RefundStatus status, String transferReference, UUID completedBy, Instant createdAt,
                   Instant completedAt, Long version) {
        if (amount <= 0) {
            throw new DomainException(ErrorCode.REFUND_INVALID);
        }
        this.id = id;
        this.paymentId = paymentId;
        this.checkoutId = checkoutId;
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.sourceKey = sourceKey;
        this.amount = amount;
        this.reason = reason;
        this.status = status;
        this.transferReference = transferReference;
        this.completedBy = completedBy;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        this.version = version;
    }

    /** {@code orderId} là null khi hoàn một khoản thu không gắn với đơn nào (trả muộn, trả hai lần). */
    public static Refund request(UUID id, UUID paymentId, UUID checkoutId, UUID orderId, UUID buyerId, String sourceKey,
                                 long amount, String reason, Instant now) {
        return new Refund(id, paymentId, checkoutId, orderId, buyerId, sourceKey, amount, reason, RefundStatus.PENDING,
                null, null, now, null, null);
    }

    public static Refund restore(UUID id, UUID paymentId, UUID checkoutId, UUID orderId, UUID buyerId, String sourceKey,
                                 long amount, String reason, RefundStatus status, String transferReference,
                                 UUID completedBy, Instant createdAt, Instant completedAt, Long version) {
        return new Refund(id, paymentId, checkoutId, orderId, buyerId, sourceKey, amount, reason, status,
                transferReference, completedBy, createdAt, completedAt, version);
    }

    public void complete(UUID adminId, String reference, Instant now) {
        if (status != RefundStatus.PENDING || reference == null || reference.isBlank() || reference.length() > 100) {
            throw new DomainException(ErrorCode.REFUND_INVALID);
        }
        status = RefundStatus.COMPLETED;
        transferReference = reference.strip();
        completedBy = adminId;
        completedAt = now;
    }

    public UUID id() { return id; }
    public UUID paymentId() { return paymentId; }
    public UUID checkoutId() { return checkoutId; }
    public UUID orderId() { return orderId; }
    public UUID buyerId() { return buyerId; }
    public String sourceKey() { return sourceKey; }
    public long amount() { return amount; }
    public String reason() { return reason; }
    public RefundStatus status() { return status; }
    public String transferReference() { return transferReference; }
    public UUID completedBy() { return completedBy; }
    public Instant createdAt() { return createdAt; }
    public Instant completedAt() { return completedAt; }
    public Long version() { return version; }
}
