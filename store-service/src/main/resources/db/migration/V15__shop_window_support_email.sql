ALTER TABLE shop_window
    ADD COLUMN support_email varchar(120) NOT NULL DEFAULT '';

COMMENT ON COLUMN shop_window.support_email IS
    'Optional public contact. Empty is allowed. It is not a second shop.';
