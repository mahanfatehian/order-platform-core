CREATE TABLE tax_rate_changes (
    id UUID PRIMARY KEY,
    country VARCHAR(2) NOT NULL,
    previous_bps INTEGER NOT NULL CHECK (previous_bps >= 0 AND previous_bps <= 10000),
    next_bps INTEGER NOT NULL CHECK (next_bps >= 0 AND next_bps <= 10000),
    actor_user_id UUID,
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_tax_rate_changes_country CHECK (country = 'IR'),
    CONSTRAINT ck_tax_rate_changes_changed CHECK (previous_bps <> next_bps)
);

CREATE INDEX ix_tax_rate_changes_changed_at ON tax_rate_changes (changed_at DESC, id DESC);
