CREATE TABLE quiet_hours (
    id INTEGER PRIMARY KEY,
    hour INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
