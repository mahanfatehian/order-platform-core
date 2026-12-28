CREATE TABLE restock_watches (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    product_id UUID NOT NULL REFERENCES products (id),
    created_at TIMESTAMPTZ NOT NULL
);
CREATE UNIQUE INDEX uq_restock_watches_user_product ON restock_watches (user_id, product_id);
CREATE INDEX idx_restock_watches_created ON restock_watches (created_at);
