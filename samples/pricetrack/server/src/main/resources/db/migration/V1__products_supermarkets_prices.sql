-- PriceTrack's tables. Users live in the auth library's auth_users (db/backend-auth), migrated first.
-- Deletes are soft (deleted_at_millis), so offline clients that re-create a row with the same id bring it back, and
-- delta sync can later report deletions.

CREATE TABLE products (
    id                UUID PRIMARY KEY,
    name              TEXT   NOT NULL,
    helper_text       TEXT,
    barcode           TEXT,
    brand             TEXT,
    image_path        TEXT,
    created_by        UUID   NOT NULL REFERENCES auth_users (id),
    updated_at_millis BIGINT NOT NULL,
    deleted_at_millis BIGINT
);

CREATE INDEX products_name_idx ON products (lower(name)) WHERE deleted_at_millis IS NULL;
CREATE INDEX products_brand_idx ON products (brand) WHERE deleted_at_millis IS NULL;

-- owner_id NULL: a shared supermarket every user sees and nobody edits through the API.
CREATE TABLE supermarkets (
    id                UUID PRIMARY KEY,
    name              TEXT   NOT NULL,
    logo_uri          TEXT   NOT NULL,
    maps_link         TEXT   NOT NULL,
    owner_id          UUID REFERENCES auth_users (id),
    updated_at_millis BIGINT NOT NULL,
    deleted_at_millis BIGINT
);

CREATE INDEX supermarkets_owner_idx ON supermarkets (owner_id);

CREATE TABLE product_prices (
    id                 UUID PRIMARY KEY,
    owner_id           UUID   NOT NULL REFERENCES auth_users (id),
    product_id         UUID   NOT NULL REFERENCES products (id),
    supermarket_id     UUID   NOT NULL REFERENCES supermarkets (id),
    amount_cents       BIGINT NOT NULL CHECK (amount_cents >= 0),
    recorded_at_millis BIGINT NOT NULL,
    updated_at_millis  BIGINT NOT NULL,
    deleted_at_millis  BIGINT
);

CREATE INDEX product_prices_owner_product_idx ON product_prices (owner_id, product_id);
