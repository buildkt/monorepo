CREATE TABLE auth_users (
    id                UUID PRIMARY KEY,
    email             TEXT   NOT NULL,
    password_hash     TEXT   NOT NULL,
    created_at_millis BIGINT NOT NULL
);

-- Emails are stored lower-cased; the index makes them unique regardless.
CREATE UNIQUE INDEX auth_users_email_key ON auth_users (lower(email));

CREATE TABLE auth_refresh_tokens (
    id                UUID PRIMARY KEY,
    user_id           UUID   NOT NULL REFERENCES auth_users (id) ON DELETE CASCADE,
    family_id         UUID   NOT NULL,
    token_hash        TEXT   NOT NULL UNIQUE,
    expires_at_millis BIGINT NOT NULL,
    revoked_at_millis BIGINT,
    created_at_millis BIGINT NOT NULL
);

CREATE INDEX auth_refresh_tokens_family_idx ON auth_refresh_tokens (family_id);
