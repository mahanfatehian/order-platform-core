CREATE TABLE price_changes (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products (id),
    old_price NUMERIC(10, 2) NOT NULL,
    new_price NUMERIC(10, 2) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_price_changes_changed ON price_changes (changed_at DESC);
