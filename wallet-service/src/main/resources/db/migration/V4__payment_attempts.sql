CREATE TABLE payment_attempts (
    id UUID PRIMARY KEY,
    intent_id UUID NOT NULL REFERENCES payment_intents (id),
    outcome VARCHAR(16) NOT NULL,
    authority VARCHAR(200),
    reported_amount BIGINT,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_payment_attempts_outcome CHECK (outcome IN ('SUCCEEDED', 'PENDING', 'FAILED', 'CANCELLED'))
);
