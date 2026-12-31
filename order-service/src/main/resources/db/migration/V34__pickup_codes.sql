CREATE TABLE pickup_codes (
    order_id UUID PRIMARY KEY REFERENCES orders (id),
    code VARCHAR(4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
