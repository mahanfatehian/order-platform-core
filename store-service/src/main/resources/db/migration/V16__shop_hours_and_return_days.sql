-- Hours and the return window live on the one shop. They do not open a second brand.
ALTER TABLE shop_window
    ADD COLUMN open_days varchar(40) NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT,SUN',
    ADD COLUMN return_days smallint NOT NULL DEFAULT 30,
    ADD CONSTRAINT shop_window_return_days CHECK (return_days BETWEEN 0 AND 30);

COMMENT ON COLUMN shop_window.open_days IS
    'Days that accept a new order. Empty means closed all week. Not a launch.';
COMMENT ON COLUMN shop_window.return_days IS
    'Days after delivery a return may be requested. Zero means no return. Not a tax rule.';
