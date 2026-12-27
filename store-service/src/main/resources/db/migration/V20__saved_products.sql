CREATE TABLE saved_products (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    product_id UUID NOT NULL REFERENCES products (id),
    created_at TIMESTAMPTZ NOT NULL
);
CREATE UNIQUE INDEX uq_saved_products_user_product ON saved_products (user_id, product_id);
CREATE INDEX idx_saved_products_user_created ON saved_products (user_id, created_at DESC);
