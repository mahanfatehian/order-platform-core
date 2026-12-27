-- A shop may require a minimum charge and a maximum quantity on one line.
-- Zero means the rule is off. Saving this does not move money.
ALTER TABLE shop_window
    ADD COLUMN min_order_rials bigint NOT NULL DEFAULT 0,
    ADD COLUMN max_units smallint NOT NULL DEFAULT 0,
    ADD CONSTRAINT shop_window_min_order CHECK (min_order_rials BETWEEN 0 AND 1000000000),
    ADD CONSTRAINT shop_window_max_units CHECK (max_units BETWEEN 0 AND 100);

COMMENT ON COLUMN shop_window.min_order_rials IS
    'Minimum goods rials before checkout. Zero means no minimum. Not a tax.';
COMMENT ON COLUMN shop_window.max_units IS
    'Maximum units of one product on an order. Zero means no cap.';
