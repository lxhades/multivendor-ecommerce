package com.payment_service.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;
import java.util.UUID;

@Embeddable
class AttemptEmbeddable {
    @Column(name = "attempt_id")
    UUID attemptId;
    String status;
    @Column(name = "provider_reference")
    String providerReference;
    @Column(name = "created_at")
    Instant createdAt;
    @Column(name = "completed_at")
    Instant completedAt;
}
