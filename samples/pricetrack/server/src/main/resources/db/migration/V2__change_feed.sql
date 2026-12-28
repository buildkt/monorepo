-- Delta sync: number every write to the synced tables (see db/backend-changes in library/backend/persistence).

ALTER TABLE products ADD COLUMN change_seq BIGINT NOT NULL DEFAULT nextval('change_feed_seq');
ALTER TABLE supermarkets ADD COLUMN change_seq BIGINT NOT NULL DEFAULT nextval('change_feed_seq');
ALTER TABLE product_prices ADD COLUMN change_seq BIGINT NOT NULL DEFAULT nextval('change_feed_seq');

CREATE UNIQUE INDEX products_change_seq_idx ON products (change_seq);
CREATE UNIQUE INDEX supermarkets_change_seq_idx ON supermarkets (change_seq);
CREATE UNIQUE INDEX product_prices_change_seq_idx ON product_prices (change_seq);
CREATE UNIQUE INDEX product_prices_owner_change_seq_idx ON product_prices (owner_id, change_seq);

-- For purging products and supermarkets no price refers to any more
CREATE INDEX product_prices_product_idx ON product_prices (product_id);
CREATE INDEX product_prices_supermarket_idx ON product_prices (supermarket_id);

CREATE TRIGGER products_change_lock BEFORE INSERT OR UPDATE ON products
    FOR EACH STATEMENT EXECUTE FUNCTION change_feed_lock();
CREATE TRIGGER products_change_stamp BEFORE INSERT OR UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION change_feed_stamp();

CREATE TRIGGER supermarkets_change_lock BEFORE INSERT OR UPDATE ON supermarkets
    FOR EACH STATEMENT EXECUTE FUNCTION change_feed_lock();
CREATE TRIGGER supermarkets_change_stamp BEFORE INSERT OR UPDATE ON supermarkets
    FOR EACH ROW EXECUTE FUNCTION change_feed_stamp();

CREATE TRIGGER product_prices_change_lock BEFORE INSERT OR UPDATE ON product_prices
    FOR EACH STATEMENT EXECUTE FUNCTION change_feed_lock();
CREATE TRIGGER product_prices_change_stamp BEFORE INSERT OR UPDATE ON product_prices
    FOR EACH ROW EXECUTE FUNCTION change_feed_stamp();
