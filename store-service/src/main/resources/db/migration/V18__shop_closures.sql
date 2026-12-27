CREATE TABLE shop_closures (
    closed_on DATE PRIMARY KEY,
    reason VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
