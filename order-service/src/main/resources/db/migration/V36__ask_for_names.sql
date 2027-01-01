CREATE TABLE ask_for_names (
    order_id UUID PRIMARY KEY REFERENCES orders (id),
    name VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
