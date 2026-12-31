CREATE TABLE gift_notes (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders (id),
    customer_id UUID NOT NULL,
    note VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_gift_notes_customer_created ON gift_notes (customer_id, created_at);
