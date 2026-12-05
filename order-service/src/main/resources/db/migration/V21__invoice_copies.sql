CREATE TABLE invoice_copies (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders (id),
    goods_minor BIGINT NOT NULL CHECK (goods_minor >= 0),
    rate_bps INTEGER NOT NULL CHECK (rate_bps >= 0 AND rate_bps <= 10000),
    tax_minor BIGINT NOT NULL CHECK (tax_minor >= 0),
    charged_minor BIGINT NOT NULL CHECK (charged_minor >= 0),
    copied_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_invoice_copies_sum CHECK (goods_minor + tax_minor = charged_minor)
);

CREATE INDEX ix_invoice_copies_copied_at ON invoice_copies (copied_at DESC, id DESC);
