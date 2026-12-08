package com.auth_service.adapters.in.messaging;

import com.auth_service.application.usecase.NotifySettlementPaidUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

/** Nhận MonthlySettlementPaid từ order_service. Payload sai chuyển thẳng DLT (xem KafkaConsumerErrorConfig). */
@Component
public class SettlementPaidKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(SettlementPaidKafkaConsumer.class);
    static final String EVENT_TYPE = "MonthlySettlementPaid";

    private final NotifySettlementPaidUseCase useCase;
    private final ObjectMapper objectMapper;

    public SettlementPaidKafkaConsumer(NotifySettlementPaidUseCase useCase, ObjectMapper objectMapper) {
        this.useCase = useCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${auth.kafka.settlement-paid-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String payload) {
        SettlementPaidEvent event;
        try {
            event = objectMapper.readValue(payload, SettlementPaidEvent.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("JSON MonthlySettlementPaid không hợp lệ", ex);
        }
        if (event.eventId() == null || event.sellerId() == null || event.period() == null
                || event.transferReference() == null) {
            throw new IllegalArgumentException("Thiếu trường bắt buộc (eventId, sellerId, period, transferReference)");
        }
        if (!EVENT_TYPE.equals(event.eventType())) {
            throw new IllegalArgumentException("Loại sự kiện không được hỗ trợ: " + event.eventType());
        }
        log.info("Nhận MonthlySettlementPaid: eventId={}, period={}", event.eventId(), event.period());
        useCase.execute(new NotifySettlementPaidUseCase.Command(
                event.eventId(), event.eventType(), event.sellerId(), event.shopName(), event.period(),
                event.orderCount(), event.grossAmount(), event.commissionAmount(), event.netAmount(),
                event.transferReference(), event.paidAt()));
    }

    /** Bỏ qua trường lạ để producer có thể thêm trường mà không vỡ consumer. */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    record SettlementPaidEvent(
            UUID eventId, String eventType, UUID settlementId, UUID shopId, UUID sellerId, String shopName,
            String period, int orderCount, long grossAmount, long commissionAmount, long netAmount,
            String transferReference, Instant paidAt) {
    }
}
