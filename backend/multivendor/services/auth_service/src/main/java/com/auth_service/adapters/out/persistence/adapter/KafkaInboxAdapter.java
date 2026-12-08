package com.auth_service.adapters.out.persistence.adapter;

import com.auth_service.adapters.out.persistence.repository.KafkaInboxJpaRepository;
import com.auth_service.application.port.out.InboxPort;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.UUID;

@Repository
public class KafkaInboxAdapter implements InboxPort {

    private final KafkaInboxJpaRepository repository;

    public KafkaInboxAdapter(KafkaInboxJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean tryClaim(String consumerName, UUID eventId, String eventType) {
        Objects.requireNonNull(consumerName);
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(eventType);
        return repository.insertIfAbsent(UUID.randomUUID(), consumerName, eventId, eventType) == 1;
    }
}
