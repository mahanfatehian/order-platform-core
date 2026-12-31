CREATE TABLE box_sizes (
    order_id UUID PRIMARY KEY REFERENCES orders (id),
    box_size VARCHAR(8) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
