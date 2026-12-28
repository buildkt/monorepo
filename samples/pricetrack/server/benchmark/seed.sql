-- Benchmark data: 10,000 products, 50 supermarkets, and 100,000 prices spread over the benchmark's users, which
-- benchmark.js signed up before (`k6 run -e PHASE=signup`). Run it with psql on an otherwise empty database.
-- Never on one with real users: it confirms the emails of every bench-*@example.com account.

\set ON_ERROR_STOP on
BEGIN;

UPDATE auth_users SET email_verified_at_millis = created_at_millis WHERE email LIKE 'bench-%@example.com';

INSERT INTO products (id, name, helper_text, barcode, brand, created_by, updated_at_millis)
SELECT gen_random_uuid(),
       (ARRAY['Milk', 'Bread', 'Coffee', 'Rice', 'Pasta', 'Cheese', 'Yogurt', 'Butter', 'Juice', 'Tea'])[1 + n % 10]
           || ' ' || n,
       (100 + n % 900) || ' g',
       lpad(n::text, 13, '0'),
       'Brand ' || n % 200,
       (SELECT id FROM auth_users ORDER BY email LIMIT 1),
       1700000000000 + n
FROM generate_series(1, 10000) AS n;

INSERT INTO supermarkets (id, name, logo_uri, maps_link, updated_at_millis)
SELECT gen_random_uuid(), 'Supermarket ' || n, '', '', 1700000000000 + n
FROM generate_series(1, 50) AS n;

WITH p AS (SELECT id, row_number() OVER (ORDER BY id) - 1 AS i FROM products),
     s AS (SELECT id, row_number() OVER (ORDER BY id) - 1 AS i FROM supermarkets),
     u AS (SELECT id, row_number() OVER (ORDER BY email) - 1 AS i, count(*) OVER () AS total
           FROM auth_users WHERE email LIKE 'bench-%@example.com')
INSERT INTO product_prices
    (id, owner_id, product_id, supermarket_id, amount_cents, recorded_at_millis, updated_at_millis)
SELECT gen_random_uuid(), u.id, p.id, s.id, 50 + n * 7919 % 2000, 1700000000000 + n, 1700000000000 + n
FROM generate_series(1, 100000) AS n
JOIN p ON p.i = n % 10000
JOIN s ON s.i = n % 50
JOIN u ON u.i = (n / 7) % u.total;

COMMIT;
ANALYZE;
