# Plan: Replace PriceTrack's Supabase backend with an own Kotlin + Ktor server (2026-12-10)

Scope: move `samples/pricetrack` from Supabase to a backend we own, written in Kotlin with Ktor, as part of the
showcase. Includes a deliverable to document hosting options, their prices and a benchmark.

## Status (2026-12-24)

| Milestone | State |
|---|---|
| M1 Own server | Done |
| M2 Full auth | Built and tested. Not tried with a real email provider or a real Google client id |
| M3 Sync | Built and tested, including two simulated devices. Not tried on real devices |
| M4 Production | Image, compose setup, S3, metrics, benchmark scripts and the [hosting comparison](../strategy/pricetrack-backend-hosting.md) are written. **Open, and needs accounts:** choosing a host, the domain, deploying, benchmark numbers, a restore drill, and switching Supabase off |
| M5 Template-ready | Done: [backend generation guide](../guides/backend-generation.md), library READMEs, spec template, agent guides |

What differs from the plan: tests use an embedded PostgreSQL instead of Testcontainers and emails go to the console
instead of Mailpit, so neither needs Docker. The sync cursor is an opaque text rather than a number.

## Decisions (2026-12-10)

| # | Question | Decision | Consequence for the plan |
|---|---|---|---|
| 1 | API style | **Option B: clean REST API** | §2, §3 |
| 2 | Showcase or internal | **Part of the showcase, and a template for future projects** | Reusable backend libraries, convention plugins, architecture rules and a backend generation guide (Phases 1, 12) |
| 3 | Existing Supabase users/data | **Fresh start** | No user/data migration; Phase 10 is only a cutover. Phase 0 still exports the schema and RLS policies as the specification |
| 4 | Supabase extras to keep | **Password reset, email verification, OAuth** | Server auth flows, an email provider, deep links and new Android auth screens (Phases 3b, 3c, 7c) |
| 5 | Optional improvements | **Delta sync: yes. Batched push: yes. Push notifications: no** | Server sync endpoints (Phase 4b) and a `SyncManager` rewrite (Phase 7b) |

Assumption to confirm: OAuth means **Sign in with Google** through Credential Manager (the app already uses it for
passwords and passkeys); other providers reuse the same server design at ~1 day each.

## TL;DR

| | |
|---|---|
| Size | **Large: ~44–63 person-days** (≈ 9–13 weeks for one developer). A first usable milestone (own server + current app features, local compose) is ~18 days |
| Android impact | The 4 Supabase `Ktor*RemoteDataSource` classes, DTOs, `RemoteModule`, `ErrorMapper` and the image URL builder; **plus** a `SyncManager` rewrite for delta sync / batched push and new auth screens (forgot/reset password, email verification, Google sign-in). Domain models, Room entities, other features and `ConflictResolver` keep their shape |
| Hardest parts | Owning auth (passwords, tokens, reset/verification, Google ID tokens), replacing row-level security with explicit authorization, getting delta sync + tombstones right, and making the backend reusable without over-engineering it |
| Hosting | Decided by the Phase 6 document (now also covering transactional email providers) before Phase 9 |

## 1. What pricetrack uses today

All Supabase traffic goes through one `HttpClient` (`@SupabaseHttpClient` in
`composition/.../dependencies/RemoteModule.kt`) to `https://tohdrpumaltxjftpyhef.supabase.co/`, with the `apikey`
header and a bearer token added by an interceptor; a 401 clears the session.

| Supabase service | Endpoint used | Client code | Calls |
|---|---|---|---|
| **Auth (GoTrue)** | `POST auth/v1/token?grant_type=password`, `POST auth/v1/token?grant_type=refresh_token`, `POST auth/v1/signup` | `KtorAuthRemoteDataSource`, `AuthResponseDto`, `AuthErrorResponseDto` | 3 |
| **PostgREST** `products` | `GET` with `Range` + `Prefer: count=exact`, `or=(name.ilike.*q*,brand.ilike.*q*)`, `brand=eq.x`, `id=eq.x`; `POST`/`PATCH` with `Prefer: return=representation`; `DELETE` | `KtorProductRemoteDataSource`, `ProductRemoteMediator`, `SyncManager` | 5 |
| **PostgREST** `product_prices` | list (optionally `product_id=eq.x`), get, create, update, delete | `KtorPriceRemoteDataSource`, `SyncManager` | 5 |
| **PostgREST** `supermarkets` | list, create, update, delete | `KtorSupermarketRemoteDataSource`, `SyncManager` | 4 |
| **Storage** bucket `product-images` | `PUT storage/v1/object/product-images/{path}` (`x-upsert`), public read `storage/v1/object/public/product-images/{path}` | `KtorProductRemoteDataSource.uploadProductImage`, `ProductRepositoryImpl.buildImageUrl` | 2 |

Open Food Facts uses its own client and is **not affected**.

Things the client silently depends on, which the new server must reproduce or the client must stop relying on:

- **Row-level security** decides what each user can read and write. It is configured only in the Supabase project:
  **no schema, RLS policy, trigger or storage policy is in this repository.** Phase 0 exports it as the spec.
- `user_id` on prices and supermarkets is filled server-side (default `auth.uid()` or trigger); the client never
  sends it.
- `updated_at_millis` is nullable in the DTOs and the client falls back to `System.currentTimeMillis()`; LWW in
  `ConflictResolver` depends on whoever sets it. The new server owns it explicitly.
- `ErrorMapper` detects wrong credentials by searching the 400 body for `invalid_credentials` (GoTrue's format).
- Session: `AuthResponseDto` → `Session(accessToken, refreshToken, userId, email, expiresAt)`; refresh when
  `expiresAt` passes (`AuthRepositoryImpl.refreshSession`).
- `ProductRepositoryImpl` hard-codes `SUPABASE_URL` to build public image URLs; this moves to configuration.
- Sync today pulls all supermarkets and only the first 100 products, never pulls prices, and server-side deletes
  never reach other devices. Delta sync (decision 5) fixes all four.

## 2. API (Option B)

```
# Auth
POST   /api/v1/auth/signup                 {email,password}         -> 201 {user, session?}  (session only once verified, see 3b)
POST   /api/v1/auth/login                  {email,password}         -> {accessToken, refreshToken, expiresAt, user{id,email,emailVerified}}
POST   /api/v1/auth/refresh                {refreshToken}           -> same (rotates the refresh token)
POST   /api/v1/auth/logout                 {refreshToken}           -> 204
POST   /api/v1/auth/google                 {idToken, nonce}         -> same as login (creates or links the account)
POST   /api/v1/auth/email/verify           {token}                  -> session
POST   /api/v1/auth/email/verify/resend    {email}                  -> 202 (always, no account enumeration)
POST   /api/v1/auth/password/forgot        {email}                  -> 202 (always)
POST   /api/v1/auth/password/reset         {token, newPassword}     -> 204 (revokes all refresh tokens)

# Resources
GET    /api/v1/products?offset&limit&query&brand                     -> [ProductDto]
GET    /api/v1/products/{id}                                         -> ProductDto | 404
PUT    /api/v1/products/{id}               (idempotent create/update, client UUID) -> ProductDto
DELETE /api/v1/products/{id}                                         -> 204 (soft delete, tombstone)
PUT    /api/v1/products/{id}/image         (bytes)                   -> {imagePath, imageUrl}
GET|PUT|DELETE /api/v1/prices/{id}, GET /api/v1/prices?productId=
GET    /api/v1/supermarkets, PUT|DELETE /api/v1/supermarkets/{id}

# Sync (decision 5)
GET    /api/v1/sync/changes?since=<cursor>&limit=500                 -> {products[], prices[], supermarkets[], deletedIds{...}, nextCursor, hasMore}
POST   /api/v1/sync/push                   {operations[ {entity, op, id, payload, updatedAtMillis} ]} (≤ 200 per call)
                                                                     -> {results[ {id, status: APPLIED|CONFLICT_REMOTE_WINS|REJECTED, entity?} ]}

# Infra
GET    /health, /ready, /.well-known/assetlinks.json (App Links for reset/verify deep links)
```

Notes:

- `PUT /{id}` makes retried pushes idempotent. The batch endpoint applies each operation with the same LWW rule as
  `ConflictResolver` (server keeps the newer `updatedAtMillis`) and reports per-item results, so one bad item never
  blocks the batch.
- The sync cursor is a server-assigned, monotonically increasing value (a `change_seq` bigint from a Postgres
  sequence, updated on every write), **not** the client's clock: avoids missing rows written with older
  `updatedAtMillis`. `updatedAtMillis` stays for LWW.
- Deletes are soft (`deleted_at`), so tombstones flow through `/sync/changes`; a purge job removes tombstones older
  than N days, and a client whose cursor is older than that does a full resync (`410 Gone` → reset cursor).
- One error body for all endpoints: `{ "code": "INVALID_CREDENTIALS" | "EMAIL_NOT_VERIFIED" | ..., "message": "..." }`,
  so `ErrorMapper` maps codes instead of matching strings.

## 3. Target architecture

### 3.1 Modules (reusable first, pricetrack second)

Decision 2 means the generic backend pieces live as libraries, and pricetrack's server only wires them and adds its
domain. The split follows the existing `library/` convention:

| Module | Contents | Reused by future projects? |
|---|---|---|
| `library/backend/core` | Ktor setup as installable plugins: content negotiation, `StatusPages` + error model, call id/logging, health/ready, config loading, Micrometer/Prometheus | Yes |
| `library/backend/persistence` | Hikari + Flyway + Exposed setup, `SyncableTable` columns (`owner_id`, `updated_at_millis`, `change_seq`, `deleted_at`), idempotent upsert with LWW, generic `changes since cursor` query, tombstone purge | Yes |
| `library/backend/auth` | Password hashing (Argon2id, bcrypt verify), JWT issue/verify, refresh-token rotation with reuse detection, single-use email tokens (verify/reset), Google ID token verification, auth routes as a Ktor plugin with a pluggable `EmailSender` and `UserStore` | Yes |
| `library/backend/email` | `EmailSender` interface + SMTP/HTTP-provider adapter + console adapter for dev, templated verify/reset mails | Yes |
| `library/backend/storage` | `ObjectStorage` interface, S3-compatible adapter, local-disk adapter for dev | Yes |
| `library/backend/testing` | Testcontainers Postgres fixture, `testApplication` helpers, auth test helpers, fake email/storage | Yes |
| `samples/pricetrack/api-contract` | `@Serializable` DTOs, route constants, error codes; JVM module used by `data` and `server` so they can't drift | Pattern reused, content app-specific |
| `samples/pricetrack/server` | `routes/` → `service/` → `repository/` per resource, sync service, Flyway migrations, `Application.kt` | App-specific |

Gradle: convention plugins `convention.ktor.library` and `convention.ktor.application` in `build-logic` (Ktor
plugin, Jib/fat jar, JUnit, ktlint, test fixtures). Register modules in `settings.gradle.kts`.

Architecture rules (machine-verifiable, like the Android ones):

- `ModuleGraphRules`: backend libraries never depend on Android modules or samples; `server` depends on
  `api-contract`, `library/backend/*` and optionally `domain`, never `data`, `composition` or features; Android
  modules never depend on `server` or `library/backend/*`; `api-contract` is a leaf (serialization only).
- Layering inside `server`: routes don't touch repositories or Exposed, services don't touch Ktor `ApplicationCall`
  (Konsist test in `server`'s test suite, or custom rules alongside `:library:detekt-rules` if feasible for JVM).
- Same dispatcher discipline as `AGENTS.md`: DB work on an injected dispatcher, no `runBlocking`.

### 3.2 Server stack

- HTTP: `ktor-server-netty` (Ktor 3.6, matching the client), kotlinx.serialization, `rate-limit` on auth routes,
  `compression`, `default-headers`, `call-id`.
- DI: Ktor's built-in DI (or Koin) — keep it simple and documented; decide in Phase 1.
- Auth: access JWT (~15–60 min), opaque refresh tokens stored hashed, rotated, with family revocation on reuse;
  Argon2id for new passwords; email verification and reset tokens hashed, single-use, short TTL; Google ID token
  verified against Google's JWKS (audience = our web client id), account linked by verified email.
- Persistence: PostgreSQL, Exposed, HikariCP, Flyway migrations checked in; `pg_trgm` index for product search if
  the benchmark asks for it.
- Authorization: explicit ownership checks in services, replacing RLS, one test per exported policy.
- Storage: S3-compatible (provider chosen in Phase 6), public URLs or presigned GETs behind a CDN.
- Email: transactional provider via HTTP API (chosen in Phase 6), console sender in dev.
- Config: HOCON + environment variables; secrets only from the environment.
- Packaging: distroless JRE 21 image; GraalVM native image variant measured in the benchmark.
- Local dev: `docker compose` with Postgres, MinIO, Mailpit (captures emails) and the server; seed script.

### 3.3 Android side

- **Networking**: `@SupabaseHttpClient` → `@PriceTrackApiClient`; base URL and image base URL from `BuildConfig`
  (`pricetrack.api.baseUrl` in `local.properties`, env var in CI, emulator default `http://10.0.2.2:8080/`); no
  `apikey`; keep the bearer interceptor and 401 handling; `ErrorMapper` maps `ErrorCode`s. DTOs come from
  `api-contract`. Keep a fake remote data source for offline simulation and tests (per `AGENTS.md`).
- **Sync** (`SyncManager`): replace per-entity push loops with batched `POST /sync/push` (pending rows read from the
  three DAOs, chunked, results applied per item), and replace the pull with a paged `GET /sync/changes` loop that
  applies upserts through `ConflictResolver` and tombstones as local deletes. Persist the cursor (DataStore or a
  Room `sync_state` table — Room migration + migration test required). Products list paging (`ProductRemoteMediator`)
  stays for search; the default list can then read Room only.
- **Auth screens** (new MVI screens following `docs/guides/feature-generation.md`):
  - `feature/authentication-password-reset`: "Forgot password" request + "Set new password" opened from the email
    link (App Link `https://<domain>/reset?token=`).
  - Email verification: post-signup "Check your inbox" state with resend, and the verify link (App Link) completing
    sign-in.
  - "Sign in with Google" on login and create-account, through Credential Manager's `GetGoogleIdOption` in
    `SideEffects` via `ActivityProvider`.
  - Domain: new `AuthRepository` methods (`requestPasswordReset`, `resetPassword`, `verifyEmail`,
    `resendVerification`, `signInWithGoogle`) and new `AppError.AuthType`s (`EMAIL_NOT_VERIFIED`, `TOKEN_EXPIRED`, …)
    with string resources.

## 4. Work breakdown and effort

Estimates for one developer who knows Kotlin and this repo.

| # | Phase | Main tasks | Days |
|---|---|---|---|
| 0 | Discovery | `supabase db dump --schema-only` incl. RLS, storage policies, triggers; turn it into the authorization spec | 1 |
| 1 | Skeleton + conventions | `library/backend/core`, `api-contract`, `server` modules; two convention plugins; module-graph + layering rules; compose file; CI build/test | 3–4 |
| 2 | Persistence | `library/backend/persistence`; Flyway migrations (fresh schema with sync columns); Exposed tables; repositories | 2–3 |
| 3a | Auth core | `library/backend/auth`: signup/login/refresh/logout, hashing, JWT, rotation, rate limits, error codes | 3–4 |
| 3b | Email flows | `library/backend/email`; verification + reset tokens and routes; templates; Mailpit in dev; App Links `assetlinks.json` | 3–5 |
| 3c | Google OAuth (server) | ID token verification, account create/link rules, tests | 1.5–2 |
| 4a | Resource APIs | products (pagination, query, brand), prices, supermarkets; idempotent PUT; ownership checks; server-owned timestamps | 3–4 |
| 4b | Sync APIs | `change_seq`, `/sync/changes` with cursor + tombstones, `/sync/push` batch with LWW per item, purge job, 410 resync | 2–3 |
| 5 | Image storage | `library/backend/storage`; upload validation; public URL strategy | 1.5–2 |
| 6 | **Hosting, pricing, benchmark (+ email) document** | see §5 | 3.5–4.5 |
| 7a | Android networking | data sources, DTOs from `api-contract`, `RemoteModule`, `BuildConfig`, `ErrorMapper`, image URL, fake data source, update `SupabaseHttpClientTest` | 2–3 |
| 7b | Android sync | `SyncManager` rewrite (batch push, delta pull, cursor), Room migration + test, `SyncManager` tests | 2–3 |
| 7c | Android auth screens | password reset (2 screens), email verification state, Google sign-in on 2 screens, domain + errors + strings, reducer/side-effect/screenshot tests, deep links | 4–5 |
| 8 | Testing | Testcontainers integration tests, auth security tests (token reuse, enumeration, expiry), sync conflict tests, contract tests client↔server, app smoke test | 4–5 (partly overlaps above) |
| 9 | Deploy & ops | deploy workflow on the chosen host, TLS + domain, secrets, DB backups + restore drill, metrics/alerts, email domain (SPF/DKIM/DMARC) | 2–3 |
| 10 | Cutover (fresh start) | point release build at the new API, decommission the Supabase project, remove Supabase key/config and docs | 0.5–1 |
| 11 | Pricetrack docs | `samples/pricetrack/README.md`, `samples/pricetrack/server/README.md`, root `AGENTS.md` (orientation table, data-layer and auth sections no longer Supabase-specific) | 1 |
| 12 | Reusability package | `docs/guides/backend-generation.md` (new endpoint / resource / syncable entity, like `feature-generation.md`), `AGENTS.md` for `library/backend/` and the server, API section in `docs/specs/_TEMPLATE_FEATURE_SPEC.md`, README per library, "new project from template" checklist | 3–4 |
| | **Total** | | **~44–63** |

**Milestones**

1. **M1 — Own server, current features** (~18 d): phases 0, 1, 2, 3a, 4a, 5, 7a on local compose. The app works as
   today against our server.
2. **M2 — Full auth** (+~10 d): 3b, 3c, 7c.
3. **M3 — Sync** (+~5 d): 4b, 7b.
4. **M4 — Production** (+~8 d): 6, 8 (remaining), 9, 10.
5. **M5 — Template-ready** (+~5 d): 11, 12. Parts of 12 are written alongside each phase; this is the final pass.

Phase 6 can start as soon as M1 runs, in parallel with M2/M3.

Out of scope: push notifications (decision 5), user/data migration from Supabase (decision 3), OAuth providers other
than Google (≈ +1 d each), admin dashboard, multi-region, a reusable Android sync library (possible follow-up once the
server side has proven the shape).

## 5. Phase 6 — Hosting, pricing and benchmark document

Deliverable: `docs/strategy/pricetrack-backend-hosting.md`, plus the benchmark scripts in
`samples/pricetrack/server/benchmark/` so the numbers can be reproduced. Started after M1, so it measures the real
service.

### 5.1 Options to cover

| Category | Candidates |
|---|---|
| Baseline | Supabase as today (free and Pro tiers) — the cost and latency we are replacing |
| Serverless containers | Google Cloud Run + Cloud SQL or Neon; AWS App Runner / ECS Fargate + RDS; Azure Container Apps + Azure Database for PostgreSQL |
| PaaS | Fly.io (+ Fly Postgres / Neon), Render, Railway, Koyeb, DigitalOcean App Platform + Managed Postgres |
| VPS, self-managed | Hetzner Cloud or DigitalOcean Droplet with Docker Compose (server + Postgres + MinIO + Caddy) |
| Managed Postgres | Neon, Supabase (Postgres only), RDS, Cloud SQL, provider-native options |
| Object storage | Cloudflare R2, AWS S3, Backblaze B2, Hetzner Object Storage, MinIO self-hosted |
| Transactional email | Amazon SES, Resend, Postmark, Mailgun, SendGrid, Brevo (deliverability, free tier, price per 1k mails, EU region) |

For each: how to deploy the Docker image, scaling model (scale-to-zero, always-on, autoscale), cold start, regions
near the users, TLS/custom domain, backups, secrets, logs/metrics, vendor lock-in, operational burden (who patches
the OS and Postgres), and free-tier limits.

### 5.2 Pricing

- Cost model for three load profiles, stated as assumptions: **Hobby** (≤100 MAU, ~50k requests/month, 1 GB DB,
  2 GB images, ~200 mails), **Small** (~10k MAU, ~5M requests/month, 10 GB DB, 50 GB images, ~5k mails), **Growth**
  (~100k MAU, ~50M requests/month, 50 GB DB, 500 GB images + egress, ~50k mails).
- Per option and profile: compute, database, storage, egress, backups, email, and the monthly total; plus **cost per
  1M requests** derived from the benchmark throughput.
- Every price links to the vendor's pricing page with the **date checked**; note free-tier expiry and egress traps.
- An estimate of **people cost** (maintenance hours/month) next to the bill for self-managed options.

### 5.3 Benchmark

- **Tooling**: k6 (or Gatling, to stay on the JVM) scripts checked in, run from one load generator in the same region
  as each deployment; results exported as JSON and summarised in the doc; a `workflow_dispatch` CI job to rerun.
- **Scenarios** (mirroring the app's real traffic): login + refresh; paginated product list; product search; sync
  `changes` pull (first sync and incremental); sync `push` batch of 50 operations; create price; image upload
  (200 KB JPEG).
- **Profiles**: smoke, steady load (e.g. 50 RPS for 10 min), ramp to saturation, spike, cold start after idle on
  scale-to-zero platforms.
- **Metrics**: p50/p95/p99 latency, max sustained RPS at < 1% errors, error rate, cold start, memory and CPU, DB
  connections, cost per 1M requests.
- **Variants**: JVM image vs GraalVM native image on the cheapest viable size; the comparable read scenarios against
  the current Supabase project as a baseline (test data only, rate limits respected) before it is decommissioned.
- **Fairness**: same seeded dataset (e.g. 10k products / 100k prices), same region, warm-up excluded, 3 runs and the
  median reported, instance sizes recorded.

### 5.4 Output

A comparison table (cost per profile, p95 latency, max RPS, cold start, ops burden, lock-in), a recommendation per
profile ("showcase/demo" vs "production"), the chosen host and email provider for Phase 9 — and, for decision 2, a
short "default stack for future projects" section.

Effort: research and pricing 1.5–2 d, benchmark harness and dataset 1 d, runs on 3–5 shortlisted platforms and
write-up 1–1.5 d → **3.5–4.5 days**.

## 6. Risks

| Risk | Mitigation |
|---|---|
| Security of self-built auth (now including reset, verification, OAuth) | Vetted libraries only; hashed single-use tokens; no account enumeration; rate limits; a dedicated security review before cutover (`/security-review` plus a checklist in the auth library's README) |
| Delta sync correctness (missed rows, clock skew, resurrected deletes) | Server sequence cursor instead of timestamps; tombstones with a documented retention; property-style tests of interleaved pushes from two devices |
| Email deliverability | Verified sending domain with SPF/DKIM/DMARC; provider chosen in Phase 6; Mailpit in dev |
| App Links need a real domain | Decide the domain early (Phase 1); `assetlinks.json` served by the server; fall back to a custom scheme in debug |
| Reusable libraries become over-generic | Extract only what pricetrack uses; each library has one sample consumer and tests; revisit after the second project |
| RLS rules unknown | Phase 0 export first; one authorization test per policy |
| Ops burden | Prefer managed Postgres unless Phase 6 shows the difference justifies self-managing |

## Verification plan

- `./gradlew :samples:pricetrack:server:test` and `:library:backend:*:test` (route + Testcontainers tests).
- `./gradlew :samples:pricetrack:data:testDebugUnitTest` (sync, migrations) and the feature tests of the new auth
  screens.
- `./gradlew assertModuleGraph lint ktlintCheck` with the new modules and rules.
- `./gradlew :samples:pricetrack:app:testDebugUnitTest` (smoke test) and a manual run against `docker compose up`,
  including a reset and a verification email caught by Mailpit and a two-device sync scenario.
- Benchmark scripts run on demand (`workflow_dispatch`), not on every PR.
