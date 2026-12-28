CREATE TABLE shelf_places (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    code VARCHAR(16) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
