-- One shop, one window. The public pages read this row. They do not invent a second brand.
CREATE TABLE shop_window (
    id smallint PRIMARY KEY,
    display_name varchar(80) NOT NULL,
    notice varchar(400) NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT shop_window_singleton CHECK (id = 1),
    CONSTRAINT shop_window_name_present CHECK (length(btrim(display_name)) > 0)
);

INSERT INTO shop_window (id, display_name, notice, updated_at)
VALUES (1, 'Shop', '', now());

COMMENT ON TABLE shop_window IS
    'The single public shop name and notice. Not a second catalog and not a launch.';
