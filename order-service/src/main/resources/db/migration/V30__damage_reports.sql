CREATE TABLE damage_reports (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders (id),
    customer_id UUID NOT NULL,
    reason VARCHAR(180) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_damage_reports_customer_created ON damage_reports (customer_id, created_at);
