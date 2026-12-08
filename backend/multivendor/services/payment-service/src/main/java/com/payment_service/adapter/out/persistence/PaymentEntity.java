package com.payment_service.adapter.out.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "payments")
class PaymentEntity {
    @Id
    UUID id;
    @Column(name = "checkout_id")
    UUID checkoutId;
    @Column(name = "buyer_id")
    UUID buyerId;
    long amount;
    String provider;
    String status;
    @Column(name = "expires_at")
    Instant expiresAt;
    @Column(name = "paid_at")
    Instant paidAt;
    @Column(name = "created_at")
    Instant createdAt;
    @Column(name = "updated_at")
    Instant updatedAt;
    @Version
    Long version;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "payment_attempts", joinColumns = @JoinColumn(name = "payment_id"))
    @OrderColumn(name = "position")
    List<AttemptEmbeddable> attempts = new ArrayList<>();
}
