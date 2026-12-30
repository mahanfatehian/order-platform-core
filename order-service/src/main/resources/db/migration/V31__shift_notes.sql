CREATE TABLE shift_notes (
    note_date DATE PRIMARY KEY,
    note VARCHAR(200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
