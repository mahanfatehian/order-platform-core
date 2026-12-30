CREATE TABLE parcel_counts (
    order_id UUID PRIMARY KEY REFERENCES orders (id),
    pieces INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
