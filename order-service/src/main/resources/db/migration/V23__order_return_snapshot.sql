ALTER TABLE orders
    ADD COLUMN return_days_snapshot smallint NOT NULL DEFAULT 30,
    ADD COLUMN delivered_at timestamptz,
    ADD CONSTRAINT ck_orders_return_days CHECK (return_days_snapshot BETWEEN 0 AND 30);

COMMENT ON COLUMN orders.return_days_snapshot IS
    'Return window copied at checkout. A later shop change does not rewrite it. Zero means no return.';
COMMENT ON COLUMN orders.delivered_at IS
    'Set once, when the order first becomes DELIVERED. Not moved by a later read.';
