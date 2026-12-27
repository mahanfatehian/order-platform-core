CREATE TABLE shop_questions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    order_id UUID NULL,
    subject VARCHAR(80) NOT NULL,
    body VARCHAR(1000) NOT NULL,
    reply VARCHAR(1000) NOT NULL DEFAULT '',
    client_token VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    replied_at TIMESTAMPTZ NULL
);
CREATE UNIQUE INDEX uq_shop_questions_user_token ON shop_questions (user_id, client_token);
CREATE INDEX idx_shop_questions_open ON shop_questions (reply, created_at);
