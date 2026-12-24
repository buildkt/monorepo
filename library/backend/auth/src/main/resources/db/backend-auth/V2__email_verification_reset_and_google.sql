-- Accounts created with Google have no password until their owner sets one with a password reset.
ALTER TABLE auth_users ALTER COLUMN password_hash DROP NOT NULL;
ALTER TABLE auth_users ADD COLUMN email_verified_at_millis BIGINT;
ALTER TABLE auth_users ADD COLUMN google_subject TEXT UNIQUE;

-- Single-use tokens sent by email. Only their hash is stored.
CREATE TABLE auth_email_tokens (
    id                UUID PRIMARY KEY,
    user_id           UUID   NOT NULL REFERENCES auth_users (id) ON DELETE CASCADE,
    purpose           TEXT   NOT NULL CHECK (purpose IN ('VERIFY_EMAIL', 'RESET_PASSWORD')),
    token_hash        TEXT   NOT NULL UNIQUE,
    expires_at_millis BIGINT NOT NULL,
    used_at_millis    BIGINT,
    created_at_millis BIGINT NOT NULL
);

CREATE INDEX auth_email_tokens_user_idx ON auth_email_tokens (user_id, purpose);
CREATE INDEX auth_refresh_tokens_user_idx ON auth_refresh_tokens (user_id);
