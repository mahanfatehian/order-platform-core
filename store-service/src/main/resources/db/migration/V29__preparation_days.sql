CREATE TABLE preparation_days (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    days INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
