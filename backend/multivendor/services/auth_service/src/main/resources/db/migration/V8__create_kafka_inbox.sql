-- Inbox cho consumer Kafka: mỗi (consumer_name, event_id) chỉ xử lý một lần (at-least-once -> idempotent).
CREATE TABLE public.kafka_inbox_events (
    id            uuid         PRIMARY KEY,
    consumer_name varchar(100) NOT NULL,
    event_id      uuid         NOT NULL,
    event_type    varchar(100) NOT NULL,
    processed_at  timestamptz  NOT NULL,
    CONSTRAINT uk_auth_inbox_consumer_event UNIQUE (consumer_name, event_id)
);
