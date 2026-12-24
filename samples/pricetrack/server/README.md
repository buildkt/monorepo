# PriceTrack server

The PriceTrack API: Ktor, PostgreSQL (Exposed, Flyway, HikariCP), JWT auth, delta sync and image storage. It serves
the app in `samples/pricetrack` and replaces the Supabase backend; the plan is in
`docs/plans/2026-12-10-pricetrack-ktor-backend-migration.md`. Most of the plumbing comes from the reusable
[`library/backend`](../../../library/backend/README.md) modules. To build a similar server, follow
[`docs/guides/backend-generation.md`](../../../docs/guides/backend-generation.md).

## Run it

```shell
./gradlew :samples:pricetrack:server:runDev
```

`runDev` starts an embedded PostgreSQL (no Docker needed), a development token secret, and the server on
`http://localhost:8080`. Data lives only as long as the process; stop it with Ctrl+C.

Emails go to the console. To confirm an account, open the link printed there on the emulator and choose "Open the
debug app".

## Configuration

Against a real database, run `./gradlew :samples:pricetrack:server:run` (or the `installDist` output) with:

| Variable | Required | Default |
|----------|----------|---------|
| `DATABASE_URL` | yes | e.g. `jdbc:postgresql://localhost:5432/pricetrack` |
| `DATABASE_USER`, `DATABASE_PASSWORD` | yes | |
| `TOKEN_SECRET` | yes | at least 32 bytes; signs access tokens |
| `PUBLIC_URL` | yes | where users reach the server, for the links in emails: `https://api.example.com` |
| `SMTP_HOST`, `EMAIL_FROM` | yes | unless `EMAIL_DELIVERY=console`, which logs emails instead: development only |
| `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_STARTTLS` | no | `587`, none, none, `true` |
| `GOOGLE_CLIENT_ID` | no | the *web* client id; without it Google sign-in is off |
| `ANDROID_CERT_SHA256` | for App Links | the app's signing fingerprints, comma-separated |
| `ANDROID_PACKAGE` | no | `com.buildkt.pricetrack` |
| `DEBUG_LINK_SCHEME` | no | none; adds a link for debug builds to the link pages |
| `S3_BUCKET`, `S3_ACCESS_KEY_ID`, `S3_SECRET_ACCESS_KEY` | no | keeps images in a bucket |
| `S3_REGION`, `S3_ENDPOINT` | no | `auto`, AWS; the endpoint of another S3-compatible service |
| `STORAGE_DIR` | no | `./data/storage`, for images without a bucket |
| `TRUSTED_PROXIES` | behind a proxy | `0`; how many proxies every request comes through |
| `METRICS_TOKEN` | no | none; turns on `GET /metrics` (Prometheus) for this bearer token |
| `PORT` | no | `8080` |
| `TOKEN_ISSUER`, `TOKEN_AUDIENCE` | no | `pricetrack`, `pricetrack-app` |
| `AUTH_RATE_LIMIT_PER_MINUTE` | no | `20` per client address on the auth routes |

Set `TRUSTED_PROXIES` to the real number. Too low, and all users share one rate limit; too high, and a client can make
up its address and avoid the limit.

Migrations run at startup: the libraries' first (`flyway_history_auth`, `flyway_history_backend_changes`), then the
server's (`src/main/resources/db/migration`, `flyway_history_pricetrack`).

## API

All routes are in `api-contract` (`ApiRoutes`). JSON bodies; errors are `{"code": ..., "message": ...}` where `code`
is one of `ErrorCodes`. Every route except auth, health, link pages and image download needs
`Authorization: Bearer <token>`.

| Route | What it does |
|-------|--------------|
| `POST /api/v1/auth/signup` | Creates the account and emails a link that confirms it |
| `POST /api/v1/auth/login` | Returns a session (access token, refresh token, expiry, user) |
| `POST /api/v1/auth/refresh` | Exchanges a refresh token (single use) for a new session |
| `POST /api/v1/auth/logout` | Revokes the refresh token's session |
| `GET /api/v1/products?offset&limit&query&brand` | The catalog, searchable by name or brand |
| `GET`, `PUT`, `DELETE /api/v1/products/{id}` | Read, create-or-replace, soft-delete |
| `GET /api/v1/supermarkets`, `GET`/`PUT`/`DELETE …/{id}` | Shared supermarkets plus the user's own |
| `GET /api/v1/prices?productId`, `GET`/`PUT`/`DELETE …/{id}` | The user's prices |
| `GET /api/v1/sync/changes?since&limit` | What changed after a cursor; 410 when the device has to start over |
| `POST /api/v1/sync/push` | Applies up to 200 offline edits in order; the last edit wins |
| `PUT /api/v1/images/products/{productId}` | Uploads a JPEG, PNG or WebP (5 MB max); returns `imagePath` |
| `GET /api/v1/images/{path}` | Downloads an image; public |
| `GET /health`, `GET /ready` | Liveness; readiness (checks the database) |

The remaining auth routes (confirming an email, resetting a password, Google sign-in) are in `ApiRoutes.Auth`. The
links in emails lead to small pages (`LinkRoutes`); on Android the app opens instead, which
`/.well-known/assetlinks.json` allows.

Writes are `PUT` by client-generated id, so they can be retried safely; `DELETE` of something already gone succeeds.

## Sync

Every write to a synced table gets the next number of one database sequence. A device stores the cursor from its last
pull and asks for what came after it; clocks only decide which of two edits of the same row is newer. Deleted rows
stay for 90 days so devices hear of them. A device that was offline for longer gets a 410 and pulls everything again,
keeping its unsent edits. The mechanism is `ChangeFeed` in `library/backend/persistence`.

## Authorization rules

Supabase's row-level security wasn't in the repository, so these rules were chosen from how the app uses the data:

- **Products** are a shared catalog: everyone reads them; only the user who created one may change it, delete it or
  replace its image (403 otherwise).
- **Supermarkets** are shared (no owner, read-only, 403 on change) or the user's own (invisible to others, 404).
- **Prices** are private to the user who recorded them.

## Tests

```shell
./gradlew :samples:pricetrack:server:test
```

Route tests run the whole module on a fresh embedded database per test (`ServerTest`). `ContractTest` checks that
every error code the server sends is in the contract.

## Deploy

The "PriceTrack server image" workflow builds the image and checks that it starts. Run by hand from the Actions tab,
it can also publish it to the GitHub container registry. On your machine:

```shell
./gradlew :samples:pricetrack:server:installDist
docker build -t pricetrack-server samples/pricetrack/server
```

**On one machine with Docker:** copy `deploy/` to it, copy `.env.example` to `.env` and fill it in, point the domain to
the machine, and run `docker compose up -d`. That starts Caddy (HTTPS), the server and PostgreSQL.

**On a container platform:** deploy the image with the variables above, a PostgreSQL database and a bucket, and use
`/ready` as health check. [The hosting comparison](../../../docs/strategy/pricetrack-backend-hosting.md) covers which
platform and what it costs.

Then:

- **App:** set `pricetrack.api.baseUrl` for the release build. Its host becomes the App Links host.
- **Email:** verify the sending domain with the provider (SPF, DKIM, DMARC), or confirmations land in spam.
- **Updates:** start the new version and it migrates the database. Migrations only go forward, so back up first.
- **A new `TOKEN_SECRET`** makes access tokens invalid at once. Apps refresh theirs without signing in again.

### Backups

With the compose setup you back up PostgreSQL and the images yourself. Keep the copies on another machine, and try
restoring them once.

```shell
docker compose exec -T db pg_dump -U pricetrack -Fc pricetrack > pricetrack.dump
```

After restoring a backup, make every device start over. Some have seen changes the backup doesn't have, and would
otherwise miss new ones that get the same numbers:

```sql
SELECT setval('change_feed_seq', last_value + 1000000) FROM change_feed_seq;
UPDATE change_feed_horizon SET change_seq = (SELECT last_value FROM change_feed_seq);
```

### Leaving Supabase

The decision was to start fresh, so no data moves: users sign up again. Once the new server is live and an app release
uses it:

1. Check that no installed version still uses the Supabase project.
2. Export its schema for the record.
3. Pause the project, and delete it after a few weeks.
