# PriceTrack server

The PriceTrack API: Ktor, PostgreSQL (Exposed, Flyway, HikariCP), JWT auth, and image storage. It serves the app in
`samples/pricetrack` and replaces the Supabase backend; the plan is in
`docs/plans/2026-12-10-pricetrack-ktor-backend-migration.md`. Most of the plumbing comes from the reusable
`library/backend/*` modules, so a similar project starts from those.

## Run it

```shell
./gradlew :samples:pricetrack:server:runDev
```

`runDev` starts an embedded PostgreSQL (no Docker needed), a development token secret, and the server on
`http://localhost:8080`. Data lives only as long as the process; stop it with Ctrl+C.

Against a real database, run `./gradlew :samples:pricetrack:server:run` (or the `installDist` output) with:

| Variable | Required | Default |
|----------|----------|---------|
| `DATABASE_URL` | yes | e.g. `jdbc:postgresql://localhost:5432/pricetrack` |
| `DATABASE_USER`, `DATABASE_PASSWORD` | yes | |
| `TOKEN_SECRET` | yes | at least 32 bytes; signs access tokens |
| `PORT` | no | `8080` |
| `TOKEN_ISSUER`, `TOKEN_AUDIENCE` | no | `pricetrack`, `pricetrack-app` |
| `STORAGE_DIR` | no | `./data/storage` (product images) |
| `AUTH_RATE_LIMIT_PER_MINUTE` | no | `20` per client address on the auth routes |

Migrations run at startup: the auth library's first (`flyway_history_auth`), then the server's
(`src/main/resources/db/migration`, `flyway_history_pricetrack`).

## API

All routes are in `api-contract` (`ApiRoutes`). JSON bodies; errors are `{"code": ..., "message": ...}` where `code`
is one of `ErrorCodes`. Every route except auth, health and image download needs `Authorization: Bearer <token>`.

| Route | What it does |
|-------|--------------|
| `POST /api/v1/auth/signup`, `/login` | Returns a session (access token, refresh token, expiry, user) |
| `POST /api/v1/auth/refresh` | Exchanges a refresh token (single use) for a new session |
| `POST /api/v1/auth/logout` | Revokes the refresh token's session |
| `GET /api/v1/products?offset&limit&query&brand` | The catalog, searchable by name or brand |
| `GET`, `PUT`, `DELETE /api/v1/products/{id}` | Read, create-or-replace, soft-delete |
| `GET /api/v1/supermarkets`, `GET`/`PUT`/`DELETE …/{id}` | Shared supermarkets plus the user's own |
| `GET /api/v1/prices?productId`, `GET`/`PUT`/`DELETE …/{id}` | The user's prices |
| `PUT /api/v1/images/products/{productId}` | Uploads a JPEG, PNG or WebP (5 MB max); returns `imagePath` |
| `GET /api/v1/images/{path}` | Downloads an image; public |
| `GET /health`, `GET /ready` | Liveness; readiness (checks the database) |

Writes are `PUT` by client-generated id, so the app's sync can retry them safely; `DELETE` of something already gone
succeeds.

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

## Not yet

Deployment (Dockerfile, hosting), S3 storage, email verification, password reset, Google sign-in, delta sync and
batched push come in the next milestones of the plan.
