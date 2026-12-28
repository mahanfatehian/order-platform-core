CREATE TABLE pack_notes (
    order_id UUID PRIMARY KEY REFERENCES orders (id),
    note VARCHAR(240) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
