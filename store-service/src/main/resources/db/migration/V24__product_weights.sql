CREATE TABLE product_weights (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    grams INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
