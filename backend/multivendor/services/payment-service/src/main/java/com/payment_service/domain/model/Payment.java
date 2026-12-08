package com.payment_service.domain.model;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Giao dịch thanh toán của một checkout. */
public final class Payment {

    public enum Outcome { SUCCEEDED, ATTEMPT_FAILED, DUPLICATE, REFUND_REQUIRED }

    private final UUID id;
    private final UUID checkoutId;
    private final UUID buyerId;
    private final long amount;
    private final PaymentProvider provider;
    private final Instant expiresAt;
    private final Instant createdAt;
    private final List<PaymentAttempt> attempts;
    private final Long version;
    private PaymentStatus status;
    private Instant paidAt;
    private Instant updatedAt;

    private Payment(UUID id, UUID checkoutId, UUID buyerId, long amount, PaymentProvider provider, PaymentStatus status,
                    Instant expiresAt, Instant paidAt, Instant createdAt, Instant updatedAt,
                    List<PaymentAttempt> attempts, Long version) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        }
        this.id = id;
        this.checkoutId = checkoutId;
        this.buyerId = buyerId;
        this.amount = amount;
        this.provider = provider;
        this.status = status;
        this.expiresAt = expiresAt;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.attempts = new ArrayList<>(attempts);
        this.version = version;
    }

    public static Payment open(UUID id, UUID checkoutId, UUID buyerId, long amount, PaymentProvider provider,
                               Instant expiresAt, Instant now) {
        return new Payment(id, checkoutId, buyerId, amount, provider, PaymentStatus.PENDING, expiresAt, null, now, now,
                List.of(), null);
    }

    public static Payment restore(UUID id, UUID checkoutId, UUID buyerId, long amount, PaymentProvider provider,
                                  PaymentStatus status, Instant expiresAt, Instant paidAt, Instant createdAt,
                                  Instant updatedAt, List<PaymentAttempt> attempts, Long version) {
        return new Payment(id, checkoutId, buyerId, amount, provider, status, expiresAt, paidAt, createdAt, updatedAt,
                attempts, version);
    }

    public PaymentAttempt startAttempt(UUID attemptId, Instant now) {
        if (status != PaymentStatus.PENDING || !now.isBefore(expiresAt)) {
            throw new DomainException(ErrorCode.PAYMENT_NOT_PAYABLE);
        }
        PaymentAttempt attempt = new PaymentAttempt(attemptId, PaymentAttempt.Status.CREATED, null, now, null);
        attempts.add(attempt);
        updatedAt = now;
        return attempt;
    }

    /** Áp kết quả cổng trả về. Gọi lặp cho cùng lượt thử không đổi gì. */
    public Outcome complete(UUID attemptId, boolean success, String providerReference, long paidAmount, Instant now) {
        int index = indexOf(attemptId);
        if (paidAmount != amount) {
            throw new DomainException(ErrorCode.PAYMENT_AMOUNT_MISMATCH);
        }
        PaymentAttempt attempt = attempts.get(index);
        if (attempt.status() != PaymentAttempt.Status.CREATED) {
            return Outcome.DUPLICATE;
        }
        attempts.set(index, new PaymentAttempt(attemptId,
                success ? PaymentAttempt.Status.SUCCEEDED : PaymentAttempt.Status.FAILED,
                providerReference, attempt.createdAt(), now));
        updatedAt = now;
        if (!success) {
            return Outcome.ATTEMPT_FAILED;
        }
        // Tiền đã bị trừ nhưng đơn không còn chờ nó nữa: phải hoàn.
        if (status != PaymentStatus.PENDING || now.isAfter(expiresAt)) {
            if (status == PaymentStatus.PENDING) {
                status = PaymentStatus.EXPIRED;
            }
            return Outcome.REFUND_REQUIRED;
        }
        status = PaymentStatus.SUCCEEDED;
        paidAt = now;
        return Outcome.SUCCEEDED;
    }

    public boolean expire(Instant now) {
        if (status != PaymentStatus.PENDING || now.isBefore(expiresAt)) {
            return false;
        }
        status = PaymentStatus.EXPIRED;
        updatedAt = now;
        return true;
    }

    private int indexOf(UUID attemptId) {
        for (int i = 0; i < attempts.size(); i++) {
            if (attempts.get(i).id().equals(attemptId)) {
                return i;
            }
        }
        throw new DomainException(ErrorCode.PAYMENT_NOT_FOUND);
    }

    public UUID id() { return id; }
    public UUID checkoutId() { return checkoutId; }
    public UUID buyerId() { return buyerId; }
    public long amount() { return amount; }
    public PaymentProvider provider() { return provider; }
    public PaymentStatus status() { return status; }
    public Instant expiresAt() { return expiresAt; }
    public Instant paidAt() { return paidAt; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public List<PaymentAttempt> attempts() { return List.copyOf(attempts); }
    public Long version() { return version; }
}
