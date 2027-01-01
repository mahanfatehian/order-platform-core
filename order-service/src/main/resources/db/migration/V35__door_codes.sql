CREATE TABLE door_codes (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders (id),
    customer_id UUID NOT NULL,
    code VARCHAR(8) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_door_codes_customer_created ON door_codes (customer_id, created_at);
