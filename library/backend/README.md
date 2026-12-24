# Backend libraries

What a small Ktor server needs besides its own features. `samples/pricetrack/server` uses all of them; to build
another server with them, follow [docs/guides/backend-generation.md](../../docs/guides/backend-generation.md).

They're JVM modules on the `convention.backend.library` plugin. Everything they need (clock, dispatchers, scopes) comes
in through constructors, so tests control it.

| Module | What it gives you |
|--------|-------------------|
| `core` | `installBackendCore()`: JSON, request ids, call logs, and errors as `{"code", "message"}`. `ApiException`, `healthRoutes`, typed parameters (`uuid`, `int`, `long`, `text`), `trustProxies`, `installMetrics` and `metricsRoute` |
| `persistence` | `pooledDataSource`, Flyway `migrate`, `Transactor` (Exposed transactions that suspend), and `ChangeFeed` for delta sync |
| `auth` | `AuthService`: email and password, confirming emails, password reset, Google sign-in, rotating refresh tokens. `bearerJwt` and `call.currentUser` for routes |
| `email` | `EmailSender`, with `SmtpEmailSender` for any provider and `ConsoleEmailSender` for development |
| `storage` | `ObjectStorage` for uploaded files, with a local-disk implementation |
| `storage-s3` | `S3ObjectStorage` for AWS S3, Cloudflare R2, MinIO and others. Separate, as it brings the AWS SDK |
| `testing` | `TestPostgres` (a fresh embedded PostgreSQL database per test, no Docker) and `TestClock` |

`email`, `auth` and `ChangeFeed` don't bring routes: paths and bodies belong to the app's API contract. The sample's
`auth/AuthRoutes.kt` and `sync/SyncRoutes.kt` are short enough to copy.

## Tables

A library that owns tables ships its own Flyway migrations and history table, so its version numbers never collide
with the app's. Run them before the app's migrations, which may refer to their tables:

```kotlin
AuthMigrations.migrate(dataSource)      // auth_users, auth_refresh_tokens, auth_email_tokens
ChangeFeed.migrate(dataSource)          // the change sequence and its trigger functions
migrate(dataSource, location = "classpath:db/migration", historyTable = "flyway_history_myapp")
```

## Auth

- Passwords are hashed with Argon2id. Refresh and email tokens are random, and only their hash is stored.
- A refresh token works once. Using one twice ends that login, as it may be a stolen copy. A client that loses the answer
  to a refresh is signed out by this too, so it should never cancel a refresh halfway.
- Resetting a password ends every session of the account.
- Asking for a reset or a new confirmation email never tells whether the account exists. Signing up does: a taken
  address is refused with `EMAIL_TAKEN`.
- A Google account is matched by Google's subject id, then by its verified email. If that email belongs to an account
  nobody ever confirmed, the account's old password and sessions stop working.
- Not included: rate limits. Put Ktor's `RateLimit` around the auth routes, as the sample does, and set the number of
  proxies with `trustProxies`; without it, everyone behind the proxy counts as one client.

## Delta sync

`ChangeFeed` lets clients ask for "what changed since I last looked" over several tables, with one opaque cursor.

1. Declare the table as a `SyncedTable`. It needs soft deletes, or clients would never hear of a deletion.
2. In a migration, add the column, index and triggers from the comment in
   [`V1__change_feed.sql`](persistence/src/main/resources/db/backend-changes/V1__change_feed.sql).
3. Inside `Transactor.snapshot`, call `ChangeFeed.resume` with the client's cursor; answer 410 if it returns `null`, so
   the client starts over. Read each table with `ChangeFeed.changes`. On the last page, answer with the cursor from
   `ChangeFeed.caughtUp`.
4. Delete old deletions for good with `ChangeFeed.purge`, once a day. How long you keep them is how long a device can
   stay offline and still sync incrementally.

Two rules are easy to miss:

- **Visibility.** If a change makes an old row visible to a user again (a restored product brings back its prices),
  write to those rows too, so they get a new number.
- **Throughput.** Writers of synced tables take turns, since numbers have to become visible in order. That's fine for
  hundreds of short writes per second, not for bulk imports next to live traffic.
