CREATE TABLE delivery_attempts (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders (id),
    reason VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_delivery_attempts_order_created ON delivery_attempts (order_id, created_at);
