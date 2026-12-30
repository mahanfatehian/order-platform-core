CREATE TABLE reorder_points (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    units INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
