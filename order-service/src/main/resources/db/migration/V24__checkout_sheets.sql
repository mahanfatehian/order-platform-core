CREATE TABLE checkout_sheets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    goods_rials BIGINT NOT NULL,
    rate_bps INTEGER NOT NULL,
    tax_rials BIGINT NOT NULL,
    charged_rials BIGINT NOT NULL,
    shortfall_rials BIGINT NOT NULL,
    minimum_rials BIGINT NOT NULL,
    shop_open BOOLEAN NOT NULL,
    may_place BOOLEAN NOT NULL,
    problems TEXT NOT NULL,
    notes TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_checkout_sheets_user_created ON checkout_sheets (user_id, created_at DESC);

CREATE TABLE checkout_sheet_lines (
    id UUID PRIMARY KEY,
    sheet_id UUID NOT NULL REFERENCES checkout_sheets (id),
    product_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    quantity INTEGER NOT NULL,
    line_rials BIGINT NOT NULL,
    problems TEXT NOT NULL
);

CREATE INDEX idx_checkout_sheet_lines_sheet ON checkout_sheet_lines (sheet_id);
