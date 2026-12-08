package com.payment_service.adapter.in.message;

import com.payment_service.application.usecase.PaymentCommandUseCase;
import com.payment_service.domain.model.PaymentProvider;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Component
class PaymentCommandConsumer {
    private final PaymentCommandUseCase useCase;
    private final ObjectMapper objectMapper;

    PaymentCommandConsumer(PaymentCommandUseCase useCase, ObjectMapper objectMapper) {
        this.useCase = useCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${payment.kafka.command-topic}", groupId = "${spring.kafka.consumer.group-id}")
    void consume(String payload) {
        // Dữ liệu sai ném IllegalArgumentException để vào thẳng DLT.
        JsonNode event;
        try {
            event = objectMapper.readTree(payload);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("JSON không hợp lệ", ex);
        }
        String type = text(event, "eventType");
        UUID eventId = UUID.fromString(text(event, "eventId"));
        UUID checkoutId = UUID.fromString(text(event, "checkoutId"));
        long amount = event.path("amount").asLong(0);
        switch (type) {
            case "PaymentRequested" -> useCase.open(eventId, checkoutId, UUID.fromString(text(event, "buyerId")), amount,
                    PaymentProvider.valueOf(text(event, "method")), Instant.parse(text(event, "expiresAt")));
            case "RefundRequested" -> useCase.requestRefund(eventId, checkoutId, UUID.fromString(text(event, "orderId")),
                    amount, text(event, "reason"));
            default -> throw new IllegalArgumentException("Loại sự kiện không được hỗ trợ: " + type);
        }
    }

    private static String text(JsonNode event, String field) {
        String value = event.path(field).asString("");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Thiếu trường " + field);
        }
        return value;
    }
}
