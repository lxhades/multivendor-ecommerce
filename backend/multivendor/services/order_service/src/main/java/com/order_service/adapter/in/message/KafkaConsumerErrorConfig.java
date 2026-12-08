package com.order_service.adapter.in.message;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

/**
 * Xử lý lỗi cho mọi @KafkaListener của order_service: thử lại có backoff lũy thừa,
 * hết lượt thì chuyển bản ghi sang topic "<topic gốc>.dlt" thay vì bỏ mất.
 *
 * Spring Boot tự áp CommonErrorHandler bean này vào container factory mặc định.
 * Topic .dlt phải tồn tại (xem docker/kafka/init-topics.sh).
 */
@Configuration
public class KafkaConsumerErrorConfig {
    static final String DLT_SUFFIX = ".dlt";

    @Bean
    public DefaultErrorHandler kafkaConsumerErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${order.kafka.consumer.retry-max-attempts:5}") int maxRetries,
            @Value("${order.kafka.consumer.retry-initial-interval-ms:1000}") long initialIntervalMs,
            @Value("${order.kafka.consumer.retry-max-interval-ms:30000}") long maxIntervalMs) {

        // Partition âm: để producer tự chọn, không phụ thuộc số partition của topic gốc.
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate, (record, ex) -> new TopicPartition(record.topic() + DLT_SUFFIX, -1));

        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(maxRetries);
        backOff.setInitialInterval(initialIntervalMs);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(maxIntervalMs);

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);
        // Payload hoặc dữ liệu sai: thử lại vô ích, chuyển thẳng vào DLT.
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        return handler;
    }
}
