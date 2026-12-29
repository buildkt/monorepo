# Backend generation guide

How to give an app its own Ktor server, or add a resource to an existing one. The reference is
`samples/pricetrack/server`; the reusable parts are described in [`library/backend/README.md`](../../library/backend/README.md).

## Modules

| Module | Plugin | Contains | May depend on |
|--------|--------|----------|---------------|
| `samples/<app>/api-contract` | `convention.kotlin.library` | `ApiRoutes`, DTOs, `ErrorCodes` | nothing of the app |
| `samples/<app>/server` | `convention.backend.application` | the server | `api-contract`, `library/backend/*` |
| `samples/<app>/data` | `convention.android.data` | the client | `domain`, `api-contract` |

`domain` and the features never see the contract: `data` maps DTOs to entities and domain models. `assertModuleGraph`
checks this.

## Inside the server

```
server/
├── Application.kt          main(): reads the environment, picks the dispatchers, starts Netty
├── ServerConfig.kt         every environment variable, checked at startup
├── ServerDependencies.kt   wires everything by hand; no DI framework
├── <App>Module.kt          plugins and routes
├── Tables.kt               Exposed tables; the schema itself is in resources/db/migration
└── <resource>/             Routes.kt → Service.kt → Repository.kt
```

- **Routes** parse the request, call the service and respond. No rules, no SQL.
- **Services** own the transaction, validation and authorization, and throw `ApiException`.
- **Repositories** only query, inside the caller's transaction.
- The clock and dispatchers are constructor parameters. Only `Application.kt` picks the real ones.

## Add a resource

1. **Contract**: a path object in `ApiRoutes` (with `byId()` for the client and `BY_ID_PATTERN` for the server), a
   `ThingDto` and a `ThingUpsertDto`, and new `ErrorCodes` only where the client reacts differently.
2. **Migration**: the next `V<n>__….sql`. Never change one that has been released.
   - `id UUID PRIMARY KEY`, an owner column referring to `auth_users`, `updated_at_millis`, `deleted_at_millis`.
   - If it's synced: the change feed's column, index and triggers.
3. **Table, repository, service, routes**, in a package of their own; then add them to `ServerDependencies` and the
   module function.
   - Create and replace are one `PUT` by an id the client generates, so retries are safe.
   - `DELETE` of something already gone succeeds.
   - Deny by default. What another user may not even know about is a 404; what they see but can't change is a 403.
   - Limit every text length and page size.
4. **Sync**: add it to `SyncEntity`, `SyncOperationDto`, `SyncResultDto`, `SyncChangesDto` and `SyncService`; parents
   before children.
5. **App**: the Room entity with `updatedAtMillis`, `pendingSyncState` and `isDeleted`, a migration, the mapper to
   `SyncOperationDto`, and its part in `SyncManager`. Repositories write to Room and call
   `SyncScheduler.requestSync()`; they never call the API for synced data.
6. **Tests**: see below.

## Tests

- Route tests extend a base class like `ServerTest`, which runs the whole module on a fresh database. Write one for
  each authorization rule: owner, other user, signed out.
- For sync, simulate two devices that edit the same rows in a random order and check that both end up with the same.
- `ServerConfigTest`: defaults, missing variables, and that printing the configuration shows no secret.
- On the app side, test `SyncManager` with in-memory Room and a fake remote, and the migration with
  `PriceTrackMigrationTest`'s pattern.

Run `./gradlew :samples:<app>:server:test :samples:<app>:server:ktlintCheck :samples:<app>:server:detekt assertModuleGraph`.

## Security checklist

- [ ] Secrets only from the environment; nothing secret in `toString()`, logs or the repository.
- [ ] Every route is inside `authenticate { }`, or is on a short list of public ones with a reason.
- [ ] Each query that returns private data filters by the signed-in user.
- [ ] Rate limit on every route that takes a password or sends an email, with `TRUSTED_PROXIES` set for the host.
- [ ] Uploads: allowed types, a size limit, and names made by the server.
- [ ] HTTPS only; the app allows plain HTTP to a development machine in debug builds only.

## New project checklist

1. Copy `samples/pricetrack/api-contract` and `server`, rename the package, and remove the resources you don't need.
   Start the migrations again at `V1`.
2. Register both modules in `settings.gradle.kts` and run `./gradlew generateModuleGraph`.
3. Change the defaults in `ServerConfig` (`TOKEN_ISSUER`, `TOKEN_AUDIENCE`, `ANDROID_PACKAGE`), the app name in the
   emails, and the debug link scheme.
4. In the app: the API base URL, the App Links host, and `useSessionTokens` and `SyncManager` in `data`.
5. Start it with `runDev`: sign up, open the link from the console, and sync two emulators.
6. For Google sign-in, create two OAuth clients in one Google Cloud project: *web* (its id goes to the server and the
   app) and *Android* (package name and signing fingerprint). See
   [`library/google-sign-in/README.md`](../../library/google-sign-in/README.md).
7. Pick a host with [the hosting comparison](../strategy/pricetrack-backend-hosting.md), then follow "Deploy" in
   [the server's README](../../samples/pricetrack/server/README.md).
