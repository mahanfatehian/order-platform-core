CREATE TABLE care_lines (
    product_id UUID PRIMARY KEY REFERENCES products (id),
    line VARCHAR(200) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
