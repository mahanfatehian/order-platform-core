CREATE TABLE shelf_labels (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    label VARCHAR(32) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
