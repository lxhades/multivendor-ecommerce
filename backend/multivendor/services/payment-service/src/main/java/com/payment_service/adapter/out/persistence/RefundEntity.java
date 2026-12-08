package com.payment_service.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refunds")
class RefundEntity {
    @Id
    UUID id;
    @Column(name = "payment_id")
    UUID paymentId;
    @Column(name = "checkout_id")
    UUID checkoutId;
    @Column(name = "order_id")
    UUID orderId;
    @Column(name = "buyer_id")
    UUID buyerId;
    @Column(name = "source_key")
    String sourceKey;
    long amount;
    String reason;
    String status;
    @Column(name = "transfer_reference")
    String transferReference;
    @Column(name = "completed_by")
    UUID completedBy;
    @Column(name = "created_at")
    Instant createdAt;
    @Column(name = "completed_at")
    Instant completedAt;
    @Version
    Long version;
}
