package com.payment_service.adapter.out.messaging;

import com.payment_service.application.port.PaymentEventPort;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
class OutboxEventAdapter implements PaymentEventPort {
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    OutboxEventAdapter(OutboxRepository repository, ObjectMapper objectMapper, Clock clock) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    public void paymentSucceeded(UUID checkoutId, long amount) {
        save("PaymentSucceeded", checkoutId, null, amount);
    }

    @Override
    public void paymentRefunded(UUID checkoutId, UUID orderId, long amount) {
        save("PaymentRefunded", checkoutId, orderId, amount);
    }

    private void save(String type, UUID checkoutId, UUID orderId, long amount) {
        UUID eventId = UUID.randomUUID();
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventId", eventId);
        event.put("eventType", type);
        event.put("checkoutId", checkoutId);
        event.put("orderId", orderId);
        event.put("amount", amount);
        OutboxEntity entity = new OutboxEntity();
        entity.id = eventId;
        entity.aggregateId = checkoutId;
        entity.eventType = type;
        entity.payload = objectMapper.writeValueAsString(event);
        entity.createdAt = clock.instant();
        repository.save(entity);
    }
}
