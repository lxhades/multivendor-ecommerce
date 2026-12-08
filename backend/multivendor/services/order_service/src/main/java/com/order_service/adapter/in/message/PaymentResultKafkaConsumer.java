package com.order_service.adapter.in.message;

import com.order_service.application.saga.HandlePaymentResultUseCase;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class PaymentResultKafkaConsumer {
    private final HandlePaymentResultUseCase useCase;
    private final ObjectMapper objectMapper;

    public PaymentResultKafkaConsumer(HandlePaymentResultUseCase useCase, ObjectMapper objectMapper) {
        this.useCase = useCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${order.kafka.payment-result-topic:payment.result.v1}",
            groupId = "order-payment-result-consumer")
    public void consume(String payload) {
        JsonNode event;
        try {
            event = objectMapper.readTree(payload);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Dữ liệu JSON không hợp lệ", ex);
        }
        UUID eventId = uuid(event, "eventId");
        String type = event.path("eventType").asString("");
        switch (type) {
            case "PaymentSucceeded" -> useCase.paymentSucceeded(eventId, uuid(event, "checkoutId"));
            case "PaymentRefunded" -> useCase.paymentRefunded(eventId, uuid(event, "orderId"));
            default -> throw new IllegalArgumentException("Loại sự kiện không được hỗ trợ: " + type);
        }
    }

    private static UUID uuid(JsonNode event, String field) {
        return UUID.fromString(event.path(field).asString(""));
    }
}
