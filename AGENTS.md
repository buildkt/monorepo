# Agent guide (BuildKT monorepo)

This file is the **primary map** for coding agents and humans using AI in this repository. Read it first, then open the linked docs for the task.

## Quick orientation

| Area | Role |
|------|------|
| `samples/` | Full Android apps and reference implementations (multi-module: `app`, `domain`, `data`, `feature/*`) |
| `library/coroutines/` | Standard dispatchers and scopes (`core`, `di`) |
| `library/mvi/` | Custom MVI framework (reducers, side effects, `@MviScreen`, KSP) |
| `library/design-system/` | Compose Material 3 Expressive components and tokens |
| `library/backend/` | Reusable Ktor server libraries (`core`, `persistence`, `auth`, `email`, `storage`, `storage-s3`, `testing`); see its README |
| `library/google-sign-in/` | Google sign-in for apps whose own server verifies the token |
| `docs/guides/` | Blueprints and **feature generation** docs for new work |
| `docs/specs/` | **Drop-in place** for use-case write-ups, acceptance criteria, and UI screenshots |

Nested `AGENTS.md` files under `samples/`, `docs/guides/`, etc. summarize that subtree and point back here.

## Implementing a new feature from a use case or screenshots

1. **Capture the spec** (human or agent-assisted):
   - Copy `docs/specs/_TEMPLATE_FEATURE_SPEC.md` to `docs/specs/<short-name>/README.md` (or a single `docs/specs/<short-name>.md`).
   - Fill goals, actors, flows, data, and **non-goals**.
   - Add screenshots under `docs/specs/<short-name>/images/` (PNG or JPEG). Name files by screen or step (`01-list.png`, `checkout-shipping.png`). Agents can read these files when they are in the workspace.

2. **Point the agent at the spec** in your prompt, for example:
   - `Implement the feature described in @docs/specs/my-feature/README.md using patterns from @docs/guides/feature-generation.md`
   - Attach extra images in chat if they are not committed yet.

3. **Use the reference app**: `samples/pricetrack` (full-stack, offline-first: Room, remote sync, auth, 12 feature modules).

4. **Implementation checklist** (must align with `docs/guides/feature-generation.md`):
   - Domain: pure Kotlin, repository interfaces only.
   - Data: Room + mappers in `data/local/` unless remote is explicitly required. If remote is required, implement a cache-first strategy (see `samples/pricetrack` for Room-based examples) and provide a mock data source for simulation.
   - Each screen: `*Pane`, `*UiState`, `*Intent`, `*Reducer`, `*SideEffects` in `feature/<screen>/`.
   - Business logic in reducers/side effects / domain — **not** in `Pane` composables.
   - Wire navigation and Hilt in the app module; register new Gradle modules in `settings.gradle.kts`.

5. **Validate**:
   - `./gradlew :path:to:module:ktlintCheck` and relevant `test` tasks.
   - Add or extend unit tests for Reducers and SideEffects where patterns exist (e.g. `*ReducerTest.kt`, `*SideEffectsTest.kt`).

## Essential reading order for new UI features

1. `docs/guides/feature-generation.md` — structure, templates, validation checklist.
2. `docs/guides/backend-generation.md` — if the feature has a server part.
3. `docs/guides/app-specification-template.md` — if the work is app-sized (tabs, many screens).
4. Area `AGENTS.md` for the layer you touch (`samples/`, `library/mvi/`, etc.).

## Conventions

- **Packages**: `com.buildkt.<appOrFeature>.…` as in existing modules.
- **Feature modules**: kebab-case directory names; screen package segment is one lowercase word (see `docs/guides/feature-generation.md`).
- **Gradle**: prefer existing convention plugins from `build-logic/` rather than ad-hoc config.
- **Resources**: extract all hardcoded strings to `strings.xml`. Use the naming convention: `<module_name>_<descriptive_text>_<purpose>`. Examples: `authentication_create_password_label`, `authentication_login_error_message`.

### Coroutines
- **Dispatchers**: Do not use `Dispatchers.IO` or `Dispatchers.Main` directly. Inject them using `@IoDispatcher`, `@MainDispatcher`, or `@DefaultDispatcher` qualifiers from `:library:coroutines:core`. This ensures consistency and enables testing.
- **Application Scope**: Use `@ApplicationScope` to inject a `CoroutineScope` that is tied to the application's lifecycle.
- **Integration**: The `:library:coroutines:di` module is automatically included in all sample apps via the `AndroidApplicationPlugin`.

### Machine-Verifiable Architecture Rules
All code is checked automatically; run these before opening a PR (CI runs all of them):

- **Module graph** (`./gradlew assertModuleGraph`, part of `check`): a feature depends only on `domain` and libraries,
  never on `data` or another feature; `domain` is a leaf; sample apps never depend on each other. See the README's
  "Module graph" section.
- **Detekt** (`./gradlew detekt`, part of `check`), running only the rules in `:library:detekt-rules`:
  - `InjectedDispatcher`: no `Dispatchers.IO` / `Main` / `Default`; inject `@IoDispatcher`, `@MainDispatcher` or
    `@DefaultDispatcher`.
  - `PaneInlineIo`: no `withContext`, `openInputStream`, `readBytes`, … inside `*Pane.kt`; do the work in SideEffects.
  - `HardcodedUiText`: no literal user-facing text in Panes (outside `@Preview`) or Reducers; use `strings.xml`.
  - `RawErrorMessage`: a Pane never shows `Throwable.message` or `AppError.message`; map the error type to a string
    resource.
- **Android Lint** (`./gradlew lint`), for its built-in checks, in modules with Android code: every warning fails
  the build. Findings from before this rule are in the module's `lint-baseline.xml`; fix them rather than adding to it.
- Suppress a rule or a lint check only where it genuinely doesn't apply, with `@Suppress("RuleName")` and a comment
  saying why (see `CoroutinesModule`).
- **Release build** (`./gradlew assembleRelease`) runs R8. When you add a library that uses reflection or
  serialization, add its keep rules to the app's `proguard-rules.pro` and launch the release build once (see
  "Trying a release build" in `docs/guides/testing.md`).
- **Dependency health** (`./gradlew :module:projectHealth`): advisory for now; don't add dependencies it reports as
  unused.

### Data layer
- **Local-First & Offline Support**: Room is the single source of truth. All reads occur reactively from Room DB (`Flow` or `PagingSource`).
- **Local-First Mutations**: Repositories write creates, updates, and deletes immediately to Room DB with a timestamp (`updatedAtMillis`) and sync tracking (`pendingSyncState = SYNCED, PENDING_CREATE, PENDING_UPDATE, PENDING_DELETE`). Soft deletes (`isDeleted = true`) allow offline deletions to be queued. Mutations return immediately to the UI without blocking on network calls or failing offline.
- **Schema & Migrations**: Room schemas are exported to `data/schemas/` and checked in. Every version bump needs a migration (pricetrack keeps them in `PriceTrackMigrations`) and passes the Robolectric migration test; the database is never rebuilt destructively after the first exported version, as that would lose unsynced changes. See `docs/guides/testing.md`.
- **Conflict Resolution**: Implement Last-Write-Wins (LWW) conflict resolution using `ConflictResolver` comparing local `updatedAtMillis` vs remote `updatedAtMillis`.
- **Background Sync Engine**: Repositories call `SyncScheduler.requestSync()` after each edit. It runs `SyncManager` in the background: through AndroidX WorkManager's `SyncWorker` (with `NetworkType.CONNECTED` constraint) on Android, and in a loop while the app is open on desktop. `SyncManager` must push pending rows in batches, then pull what changed after the stored cursor (`sync_state`), each page in one transaction with its cursor. Repositories never call the server for synced data. Save synced rows with `@Upsert`, never `OnConflictStrategy.REPLACE`: that deletes the old row and cascades to its children. See `samples/pricetrack/data` for the reference implementation.
- **Configuration**: Use `RemoteModule` in `composition` to configure `HttpClient`. Centralize the base URL and use `HttpClient.useSessionTokens` (in `data`) to sign requests and refresh the access token. End the session only when the server refuses the refresh, as that deletes the user's local data.
    - **API contract**: when an app has its own server, routes, DTOs and error codes live in `samples/<app>/api-contract`, used by both `data` and `server`; don't redeclare them in the client.
    - **Keys and endpoints**: never a literal in source. Read them from the git-ignored `local.properties` (with an environment variable for CI) into a `BuildConfig` field with `localSetting` (from `build-logic`; a desktop app's `BuildConfig` comes from its `generateBuildConfig` task); see `samples/pricetrack/composition/build.gradle.kts` and `samples/pricetrack/README.md`.
    - **No `runBlocking`**: Ktor interceptors and response validators already run in coroutines, so call suspend functions (such as `SessionManager`) directly.
    - **Logging**: install Ktor `Logging` in debug builds only (`BuildConfig.DEBUG`) and mask the `Authorization` header (and any key header) with `sanitizeHeader`.
- **Session Management**: Use `SessionManager` (via `DataStore`) in the `data` layer to persist `accessToken`, `refreshToken`, and `userId`. On desktop its `TokenCipher` encrypts the tokens with a key in the OS credential store. A `TokensUnavailableException` is not a sign-out: never clear local data on it.

### Presentation layer
- **MVI Screens**:
    - **Intents**: Use `Action` (e.g., `Login`) and `Result` (e.g., `LoginResult.Success`) naming for clear separation.
    - **Side Effects**:
        - **Validation & Business Logic**: Implement in the feature's `SideEffects` class (e.g., `LoginSideEffects`).
        - **Navigation**: Implement in `Navigation.kt` DSL using `sideEffects { ... }`.
    - **UI**:
        - **Material 3 Expressive**: Follow the expressive design language:
            - Use `TextStyle.Display` for bold, prominent headlines.
            - Use `TextField` for the expressive underlined style (avoid `OutlinedTextField` unless explicitly requested).
            - Buttons and TextFields inherit the expressive 20dp corner radius from `ExpressiveShapes`.
        - Use `TextField` with `errorText` and `supportingText` for validation feedback.
        - Use `passwordVisualTransformation` from `UiState` for visibility toggling.
        - **Auth Flashes**: Use a nullable `Boolean?` for authentication state in the root `UiState`. Show a loading indicator while `null` to avoid navigation flashes on app start.
        - **Loading in Forms**: Do NOT use `ScreenScaffold(isLoading = true)` for forms as it masks the entire screen. Instead, apply `isLoading` or `enabled` states to individual components (e.g., `Button(isLoading = state.isLoading)`, `TextField(enabled = !state.isLoading)`). See `samples/pricetrack/feature/authentication-login/` for the reference implementation.
        - **Biometrics & Credential Manager**:
            - **Out of the Box**: Authentication flows must support biometrics and Passkeys by default.
            - **Activity Context**: `CredentialManager` requires an `Activity` context to show the selector UI. Use the `ActivityProvider` from `:library:activity-provider` (included in `convention.android.feature`) in your `SideEffects` to obtain the current activity.
            - **Side Effects**: Business logic involving credentials should reside in `SideEffects`. Inject `ActivityProvider` and use `activityProvider.currentActivity`.
            - **Auto-Login**: Trigger automatic credential retrieval in the screen's `LaunchedEffect(Unit)`.
            - **Persistence**: Prompt users to save credentials using `CredentialManager.createCredential` after a successful manual login.
            - **Autofill**: Use `semantics { contentType = ... }` on text fields to enable system-level autocomplete suggestions.

### Error handling
- **Domain**: Define a sealed interface `AppError` to represent business and technical errors. This ensures the domain layer is platform-agnostic (see `samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/AppError.kt`).
- **Data**: Implement an `ErrorMapper.kt` in the data layer to map platform/library exceptions to `AppError`:
    - **Network**: Map Ktor's `ResponseException` to `AppError.Data.Network`.
    - **Local**: Map Room's `SQLiteException` to `AppError.Data.Local`.
    - **Auth**: Map Credential Manager's `NoCredentialException` or `GetCredentialCancellationException` to `AppError.Auth`.
    - Use a `runDataCatching` utility to wrap repository calls and consistently propagate these errors (see `samples/pricetrack/data/src/commonMain/kotlin/com/buildkt/pricetrack/data/mapper/ErrorMapper.kt`).
- **Presentation**: Resolve `AppError` into user-friendly localized strings in the UI layer. Use `@Composable` extension functions to map errors to `stringResource` calls, ensuring consistent error messaging across the app (see `samples/pricetrack/feature/authentication-create/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationcreate/CreateAccountPane.kt`).

## Pull requests and stacking

- **One PR per task.** When a task needs files that an open PR changes, stack it: base the new branch, and the PR,
  on that PR's branch. Start the PR body with a note saying so, for example "Stacked on #12 (feature/x). Merge #12
  first." CI runs for PRs into any branch, checking the changes against the branch the PR targets.
- **After the bottom PR is squash-merged**, the PRs above it still carry its old commits. Move each one onto the new
  base, bottom to top:
  1. Rebase: `git rebase --onto origin/main <old-base-commit> <branch>`. For the next PR up, the new base is the
     branch you just rebased and the old base is that branch's previous head.
  2. Check that nothing but the base changed. If `main` holds only the squashed PR on top of the old base, the
     rebased branch has the same tree as before (`git rev-parse <branch>^{tree}` equals
     `git rev-parse <old-head>^{tree}`). If `main` has moved on, compare the branch's own changes instead:
     `git diff <old-base-commit> <old-head>` against `git diff origin/main <branch>`.
  3. Push with an explicit lease, so a push someone else made in the meantime isn't overwritten:
     `git push --force-with-lease=<branch>:<old-head> origin <branch>`.
  4. Retarget the PR now at the bottom to `main` (GitHub does it when the merged branch is deleted), and update each
     PR's "Stacked on" note.

## What not to do

- Do not add Android dependencies to `domain/`.
- Do not put validation or repository calls inside `Pane` for “convenience”.
- Avoid drive-by refactors outside the requested feature scope.

If repository layout or rules conflict with product requirements, call out the conflict in the PR/summary and prefer the documented architecture unless the user explicitly overrides it.
