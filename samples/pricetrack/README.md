# PriceTrack

The reference app: an offline-first price tracker with Room as the source of truth, its own Ktor server synced in the
background, authentication and 12 feature modules. See the root `AGENTS.md` and `docs/guides/feature-generation.md`
for the patterns it shows.

| Module | What it is |
|--------|------------|
| `app`, `composition`, `feature/*`, `data`, `domain` | The Android app |
| `api-contract` | Routes, DTOs and error codes shared by the app's `data` module and the server |
| `server` | The Ktor server (see [server/README.md](server/README.md)) |

## Setup

Start the server on your machine (no Docker needed; it uses an embedded PostgreSQL):

```shell
./gradlew :samples:pricetrack:server:runDev
```

The app talks to `http://10.0.2.2:8080/`, which is that server as the Android emulator sees it. To use another
server, set its URL (ending with `/`) in the git-ignored `local.properties` at the repository root:

```properties
pricetrack.api.baseUrl=https://api.example.com/
```

`composition/build.gradle.kts` turns it into `BuildConfig.API_BASE_URL`; CI can set the `PRICETRACK_API_BASE_URL`
environment variable instead. The app holds no secret: requests carry only the signed-in user's token. Debug builds
may use plain HTTP to `10.0.2.2` and `localhost` (`app/src/debug/res/xml/`); release builds only HTTPS. Without a
server the app still builds and works offline, and syncs once it can reach one.

**Google sign-in** is hidden until `local.properties` has a client id (CI: `PRICETRACK_GOOGLE_WEB_CLIENT_ID`), the
same one as the server's `GOOGLE_CLIENT_ID`. How to create it is in
[`library/google-sign-in`](../../library/google-sign-in/README.md).

```properties
pricetrack.google.webClientId=….apps.googleusercontent.com
```

**Links in emails** (confirm an account, reset a password) open the app if the API's URL is HTTPS and the server's
`ANDROID_CERT_SHA256` names the app's signing certificate. With `runDev`, the link is in the server's console, and
its page has an "Open the debug app" link.

## Sync

Screens read only from Room. Each edit is saved there with its time and state, and `SyncManager` (in `data`) sends
them in batches and pulls what changed since the last cursor. It runs through WorkManager when there's a network, and
when the user refreshes the product list. The desktop app has no WorkManager; `DesktopSyncScheduler` is its loop. If two devices change the same row, the last edit wins.

`HttpClient.useSessionTokens` refreshes the access token when needed. The session only ends when the server
refuses that or the user signs out. Signing out deletes the local data. When the server ended the session, the data
stays, with the edits that haven't synced: signing in again sends them, unless it's another user, who starts empty.

An image picked for a product is saved on the device (`PendingImages`) and uploaded by the next sync, before its
product. If the server refuses it (over 5 MB, or not JPEG, PNG or WebP), the product keeps the image it had.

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

`RemoteModule` logs HTTP traffic in debug builds only, with the `Authorization` header masked. Release builds don't
log requests.
