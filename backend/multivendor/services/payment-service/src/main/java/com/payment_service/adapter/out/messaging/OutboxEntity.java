package com.payment_service.adapter.out.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_outbox_events")
class OutboxEntity {
    @Id
    UUID id;
    @Column(name = "aggregate_id")
    UUID aggregateId;
    @Column(name = "event_type")
    String eventType;
    String payload;
    @Column(name = "created_at")
    Instant createdAt;
    @Column(name = "published_at")
    Instant publishedAt;
}
