CREATE TABLE carrier_rejections (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders (id),
    tracking_reference VARCHAR(100) NOT NULL,
    reason VARCHAR(200) NOT NULL,
    rejected_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_carrier_rejections_rejected_at ON carrier_rejections (rejected_at DESC, id DESC);
