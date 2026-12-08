package com.payment_service.adapter.out.messaging;

import com.payment_service.application.port.InboxPort;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

/** Hai bản ghi trùng chạy song song: khóa chính chặn lúc commit, Kafka giao lại và lần sau bị bỏ qua. */
@Component
class InboxAdapter implements InboxPort {
    private final InboxRepository repository;
    private final Clock clock;

    InboxAdapter(InboxRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public boolean tryClaim(String consumerName, UUID eventId, String eventType) {
        String key = consumerName + ":" + eventId;
        if (repository.existsById(key)) {
            return false;
        }
        InboxEntity entity = new InboxEntity();
        entity.key = key;
        entity.eventId = eventId;
        entity.eventType = eventType;
        entity.processedAt = clock.instant();
        repository.save(entity);
        return true;
    }
}
