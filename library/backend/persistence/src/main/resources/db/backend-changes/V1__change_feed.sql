-- A change feed for delta sync: every insert and update of a synced table gets the next number of one sequence, so
-- "everything after number N" is what a client that has seen N is missing. An app's migration adds a table with:
--
--   ALTER TABLE things ADD COLUMN change_seq BIGINT NOT NULL DEFAULT nextval('change_feed_seq');
--   CREATE UNIQUE INDEX things_change_seq_idx ON things (change_seq);
--   CREATE TRIGGER things_change_lock BEFORE INSERT OR UPDATE ON things
--       FOR EACH STATEMENT EXECUTE FUNCTION change_feed_lock();
--   CREATE TRIGGER things_change_stamp BEFORE INSERT OR UPDATE ON things
--       FOR EACH ROW EXECUTE FUNCTION change_feed_stamp();

CREATE SEQUENCE change_feed_seq;

-- Numbers must become visible in order: if 8 committed before 7, a client that reads 8 would never ask for 7. So
-- writers take turns from their first write until they commit. The lock is taken per statement, before any row lock,
-- so two writers can't wait for each other.
CREATE FUNCTION change_feed_lock() RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    PERFORM pg_advisory_xact_lock(hashtext('change_feed'));
    RETURN NULL;
END $$;

CREATE FUNCTION change_feed_stamp() RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    NEW.change_seq := nextval('change_feed_seq');
    RETURN NEW;
END $$;

-- The highest number of a purged deletion. A client that hasn't got that far would never hear of it: it starts over.
CREATE TABLE change_feed_horizon (
    only_row   BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (only_row),
    change_seq BIGINT NOT NULL
);

INSERT INTO change_feed_horizon (change_seq) VALUES (0);
