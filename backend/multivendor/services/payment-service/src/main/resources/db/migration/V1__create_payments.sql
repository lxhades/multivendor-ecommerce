CREATE TABLE payments (
    id uuid PRIMARY KEY,
    checkout_id uuid NOT NULL,
    buyer_id uuid NOT NULL,
    amount bigint NOT NULL CHECK (amount > 0),
    provider varchar(255) NOT NULL,
    status varchar(255) NOT NULL CHECK (status IN ('PENDING','SUCCEEDED','EXPIRED')),
    expires_at timestamp(6) with time zone NOT NULL,
    paid_at timestamp(6) with time zone,
    created_at timestamp(6) with time zone NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    version bigint NOT NULL,
    CONSTRAINT uk_payments_checkout UNIQUE (checkout_id)
);
CREATE INDEX idx_payments_pending ON payments (status, expires_at);

CREATE TABLE payment_attempts (
    payment_id uuid NOT NULL REFERENCES payments (id),
    position integer NOT NULL,
    attempt_id uuid NOT NULL,
    status varchar(255) NOT NULL,
    provider_reference varchar(255),
    created_at timestamp(6) with time zone NOT NULL,
    completed_at timestamp(6) with time zone,
    PRIMARY KEY (payment_id, position)
);
CREATE INDEX idx_payment_attempts_attempt ON payment_attempts (attempt_id);

CREATE TABLE refunds (
    id uuid PRIMARY KEY,
    payment_id uuid NOT NULL REFERENCES payments (id),
    checkout_id uuid NOT NULL,
    order_id uuid,
    buyer_id uuid NOT NULL,
    source_key varchar(255) NOT NULL,
    amount bigint NOT NULL CHECK (amount > 0),
    reason varchar(255) NOT NULL,
    status varchar(255) NOT NULL CHECK (status IN ('PENDING','COMPLETED')),
    transfer_reference varchar(255),
    completed_by uuid,
    created_at timestamp(6) with time zone NOT NULL,
    completed_at timestamp(6) with time zone,
    version bigint NOT NULL,
    CONSTRAINT uk_refunds_source UNIQUE (source_key)
);
CREATE INDEX idx_refunds_status ON refunds (status, created_at);

CREATE TABLE payment_outbox_events (
    id uuid PRIMARY KEY,
    aggregate_id uuid NOT NULL,
    event_type varchar(255) NOT NULL,
    payload varchar(2000) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    published_at timestamp(6) with time zone
);
CREATE INDEX idx_payment_outbox_pending ON payment_outbox_events (published_at, created_at);

CREATE TABLE payment_inbox_events (
    inbox_key varchar(255) PRIMARY KEY,
    event_id uuid NOT NULL,
    event_type varchar(255) NOT NULL,
    processed_at timestamp(6) with time zone NOT NULL
);
