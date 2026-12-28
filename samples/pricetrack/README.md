# PriceTrack

The reference app: an offline-first price tracker with Room as the source of truth, a Supabase backend synced in the
background, authentication and 12 feature modules. See the root `AGENTS.md` and `docs/guides/feature-generation.md`
for the patterns it shows.

## Setup

The Supabase API key isn't in the source. Add it to the git-ignored `local.properties` at the repository root:

```properties
pricetrack.supabase.apiKey=<your Supabase publishable key>
```

`composition/build.gradle.kts` turns it into `BuildConfig.SUPABASE_API_KEY`, which `RemoteModule` sends. CI can set the
`PRICETRACK_SUPABASE_API_KEY` environment variable instead. Without a key the app still builds and works offline, but
its Supabase requests fail authentication.

Only the publishable key belongs here: it's meant for clients and is limited by Supabase's row-level security. Never
put a service-role key in an app.

## Desktop

```bash
./gradlew :samples:pricetrack:desktop:run
```

`desktop/` is the desktop (JVM) app: a window with pricetrack's theme and a placeholder, until the shared screens move
there ([plan](../../docs/plans/2026-12-10-desktop-support-plan.md)). It keeps its files, such as the window's size and
position, in `PriceTrack` under `%APPDATA%` (Windows), `~/Library/Application Support` (macOS) or `~/.local/share`
(Linux).

## Tests

- `./gradlew :samples:pricetrack:app:testDebugUnitTest` runs `AppSmokeTest`, which starts the whole app on
  Robolectric and goes from login to creating an account.
- `./gradlew :samples:pricetrack:data:test` runs the data layer's tests on Android (Robolectric) and desktop. They
  include `PriceTrackMigrationTest` and `DesktopDatabaseTest`, which migrate every exported schema in `data/schemas/`
  to the current version. To change the database, follow `PriceTrackMigrations`' KDoc.

## Logging

`RemoteModule` logs HTTP traffic in debug builds only, with the `apikey` and `Authorization` headers masked. Release
builds don't log requests.
