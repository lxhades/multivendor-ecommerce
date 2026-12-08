package com.payment_service.adapter.out.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.concurrent.TimeUnit;

@Component
class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;
    private final Clock clock;
    private final String topic;

    OutboxPublisher(OutboxRepository repository, KafkaTemplate<String, String> kafka, Clock clock,
                    @Value("${payment.kafka.result-topic}") String topic) {
        this.repository = repository;
        this.kafka = kafka;
        this.clock = clock;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${payment.outbox.poll-delay-ms:2000}")
    void publish() {
        for (OutboxEntity event : repository.findTop20ByPublishedAtIsNullOrderByCreatedAt()) {
            try {
                kafka.send(topic, event.aggregateId.toString(), event.payload).get(15, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                // Dừng lại để giữ thứ tự, lượt sau gửi tiếp.
                log.error("Gửi Kafka thất bại, eventId={}", event.id, ex);
                return;
            }
            event.publishedAt = clock.instant();
            repository.save(event);
        }
    }
}
