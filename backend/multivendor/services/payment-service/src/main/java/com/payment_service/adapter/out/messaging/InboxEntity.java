package com.payment_service.adapter.out.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_inbox_events")
class InboxEntity {
    @Id
    @Column(name = "inbox_key")
    String key;
    @Column(name = "event_id")
    UUID eventId;
    @Column(name = "event_type")
    String eventType;
    @Column(name = "processed_at")
    Instant processedAt;
}
