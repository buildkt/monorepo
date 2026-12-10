# Architecture Review & Improvement Plan (2026-12-08)

Scope: the whole monorepo, evaluated as a **showcase of multi-module Android architecture**.
The bar for a showcase is higher than for a product: every pattern in it gets copied, so
inconsistencies and shortcuts are the main risk, not missing features.

## Summary

| Area | Grade | One-liner |
|---|---|---|
| Module topology (app / composition / domain / data / feature) | A- | Clear, well-chosen layering; composition root is a good idea. |
| Build logic (convention plugins) | C+ | Works, but heavy duplication, `afterEvaluate`, and boilerplate that leaks into every module. |
| MVI library | B- | Nice API and docs; concurrency, error and event-delivery semantics need hardening. |
| Golden sample (pricetrack) | B | Rich and realistic; a few patterns contradict the repo's own rules. |
| Architecture enforcement | C | Text-grep rules, not wired as task inputs, partly redundant with Gradle. |
| CI / release | C | Overlapping workflows, hard-coded module lists, double-publish risk, screenshots never verified. |
| Docs / agent guides | B- | Great intent; several stale paths and references. |

## What is good (keep it)

- **Layering**: `domain` is a pure Kotlin JVM module; features depend only on `domain`; `composition`
  owns Hilt modules and the nav graph; `app` is a thin launcher. This is exactly the shape a showcase should teach.
- **Convention plugins per layer** (`convention.android.feature`, `.data`, `.composition`) express intent.
- **Version catalog + typesafe project accessors**, configuration cache, build cache enabled.
- **Reducer / SideEffect separation** is consistent; reducers are pure and tested per feature (pricetrack has a
  `*ReducerTest` and `*SideEffectsTest` for all 12 features).
- **Preview-generated Roborazzi screenshot tests** wired via convention plugin: low-cost visual coverage.
- **Offline-first data layer** in pricetrack (Room SSOT, pending-sync state, LWW `ConflictResolver`, WorkManager).
- **Agent-oriented docs** (`AGENTS.md`, specs template, feature-generation guide) are a real differentiator.

## Findings

### 1. Build logic

1. **Duplication across plugins.** `compileSdk`, `minSdk`, test runner, `consumerProguardFiles`, JUnit platform,
   toolchain are copy-pasted in 5 plugins. Extract `configureAndroidCommon()` / `configureKotlin()` / `configureCompose()`
   helpers in `internal/` (the "Now in Android" approach).
   **Done (Phase 1)**: `internal/AndroidConventions.kt` holds `configureAndroidCommon`, `configureAndroidLibrary`,
   `configureCompose` and `configurePreviewScreenshotTests`; each plugin is now just its plugin IDs and dependencies.
2. **`afterEvaluate` for Roborazzi** in `AndroidFeaturePlugin` / `AndroidCompositionPlugin`. Use
   `androidComponents.finalizeDsl { }` to read the namespace instead.
   **Done (Phase 1)**, with a lazy provider instead of `finalizeDsl`. The old `afterEvaluate` ran after Roborazzi had
   read its settings, so preview tests were never generated for any pricetrack module. They are generated now, but
   still don't run: they are JUnit 4 tests and the modules use the JUnit Platform without the Vintage engine
   (fix belongs with Phase 5 screenshot verification).
3. **Boilerplate leaks into every feature module.** All 12 feature `build.gradle.kts` files repeat
   `kotlin.parcelize`, `libs.bundles.android.feature`, `debugImplementation(ui.tooling)`, `ksp(hilt.android.compiler)`,
   `testImplementation(bundles.test.unit)`. The feature plugin already adds Hilt; move the rest in, so a feature
   module is just `plugins { convention.android.feature }` + `namespace` + `implementation(domain)`.
   Same for `app` (duplicate `ksp(hilt.compiler)` + `ksp(hilt.android.compiler)`) and `data`.
   **Done (Phase 1)**: the feature, data, composition and application plugins now add each layer's bundle, the
   Hilt/Room compilers, `ui-tooling` and the test bundles, and wire the app's own `domain` / `data` / `composition`
   module by convention. Feature build files are 7–8 lines (13 with screen-specific libraries), `data` is 7.
   `parcelize` stays opt-in. Every module resolves exactly the same dependencies as before.
4. **Plugins apply things that don't belong**: `dokka` on sample `data` modules; `ksp` on every Android library;
   `activity-provider` forced on every feature; unused `libs` val in `AndroidCompositionPlugin`;
   `AndroidLibraryPlugin` configures Kotlin *inside* the `LibraryExtension` block.
5. **Library modules bypass conventions**: `design-system:compose` and `mvi:*` re-apply `ktlint`, override test
   options (`useJUnit()` vs JUnit Platform), and copy a ~40-line POM block four times with a hard-coded version.
   Add a `convention.publishing` plugin that reads `group`/`version` from `gradle.properties`.
   **Done (Phase 1)** for `mvi:*`: `convention.publishing` holds the shared POM, signing and Maven Central setup;
   `GROUP` / `VERSION_NAME` live in `library/mvi/gradle.properties`. The MVI build files no longer re-apply ktlint
   or override test options. `design-system:compose` (`useJUnit()`) is left for the Phase 5 screenshot work.
6. **`mvi:core` is an Android library** although documented as platform-agnostic. Make it a
   `convention.kotlin.library` (or KMP) module; it only needs coroutines.
   **Done (Phase 1)**: `mvi:core`, `annotation` and `annotation-processor` use `convention.kotlin.library`. The
   published `core` artifact is now a JAR with the same classes instead of an AAR, so the next release should bump
   `VERSION_NAME` rather than reuse 0.5.0.
7. Root `build.gradle.kts` `subprojects { force(kotlinMetadataJvm) }` — cross-project configuration that hurts
   isolated projects; move into the convention plugins or a version-catalog constraint.
   **Done (Phase 1)**: `alignKotlinMetadataJvm()` in `internal/ProjectDependencies.kt`, applied by every Android
   convention plugin. The pin only matters on KSP/Hilt processor classpaths (Dagger's compiler brings 2.3.x);
   all 27 projects resolve the same dependencies as before.
8. `android.uniquePackageNames=false` and `r8.strictFullModeForKeepRules=false` deserve a comment or removal.

### 2. MVI library (`library/mvi`)

1. **Non-atomic state updates / no ordering.** `DefaultStateHolder.onIntent` launches a coroutine per intent and does
   read-reduce-write on `_uiState.value`. Correct only because `viewModelScope` is single-threaded
   `Main.immediate`; the "platform-agnostic" core gives no guarantee. Use `_uiState.update { reducer.reduce(it, intent) }`
   and process intents through a `Channel` to guarantee ordering.
   **Done (Phase 3)**: one consumer coroutine drains an unlimited `Channel`, so reductions run one at a time in
   `onIntent` order on any dispatcher. The state write is a compare-and-set loop, which is atomic against
   `restoreState`. Side effects run in their own coroutines so they don't block the queue. A test on an 8-thread
   dispatcher (10,000 intents) fails on the old code with lost updates and passes now.
2. **Side effects get the *pre-reduction* state** (`stateAtTimeOfReduction`). Surprising, undocumented in KDoc of
   `SideEffect`; decide and document (most MVI libs pass the post-reduction state).
3. **No cancellation / concurrency policy.** Search-as-you-type or repeated "load" intents run concurrently and can
   resolve out of order. Add per-side-effect strategies (`latest`, `drop`, `queue`) keyed by intent type.
   **Done (Phase 3)**: `SideEffectConcurrency` (`PARALLEL` default, `LATEST`, `DROP`, `QUEUE`), set on a side effect
   with `.latest()` / `.dropWhileRunning()` / `.queued()` and applied by the holder per intent class. Product search
   uses `latest()`, so a slow older search can no longer overwrite newer results.
4. **Unhandled exceptions crash the app.** A throwing side effect propagates into `viewModelScope`. Every pricetrack
   side effect repeats the same `try/catch AppErrorException / Exception / rethrow CancellationException` block.
   Provide an `onError` hook (or a `CoroutineExceptionHandler` + middleware) and a `runCatchingCancellable` helper.
   **Done (Phase 3)**: every `Middleware` gets an `onSideEffectError` observer (`LogMiddleware` logs it). A middleware
   implementing `SideEffectErrorHandler` (or `sideEffectErrorHandler { }`) recovers by returning an intent; without one
   the error propagates as before. Cancellation is never an error. `runCatchingCancellable` is in core; migrating
   pricetrack's try/catch blocks onto it is left for Phase 4.
5. **Navigation events can be lost.** `MutableSharedFlow(replay=0, DROP_OLDEST)` drops events emitted while the UI is
   not collecting (config change, backgrounded). Use `Channel(BUFFERED).receiveAsFlow()`.
   **Done (Phase 3)**: `navigationEvents` is now a `Flow` backed by `Channel(BUFFERED)`. Tests show events emitted
   before anyone collects reach the next collector, and are delivered once. On the old `SharedFlow`, both tests hang.
6. **Type safety holes**: `SideEffectResult.Navigation(event: Any)` + silent `as? NavEvent ?: return`; generated
   `SideEffectMap` entries are typed to the base intent, so implementations do runtime `if (intent !is X) error(...)`.
   The KSP processor knows the subtype — generate `SideEffect<S, X>` per entry.
   **Navigation part done (Phase 3)**: `SideEffect`, `SideEffectResult` and `SideEffectMap` take an `out N` navigation
   type parameter, so a wrong navigation type no longer compiles and the cast is gone. Side effects that never navigate
   are `SideEffect<S, I, Nothing>`, so the `sideEffect {}` / `observableSideEffect {}` call sites didn't change.
   Middlewares see `SideEffect<S, I, *>`, so the `Middleware` API keeps two type parameters.
   **Per-intent part done (Phase 3)**: the new `IntentSideEffect<S, in T, out I, out N>` takes the intent subtype `T`
   and produces the screen's intents `I`, and `SideEffect<S, I, N>` is the case `T = I`. Generated `SideEffectMap`
   properties are typed per subtype, and `get` binds each one to the smart-cast intent (`boundTo`). Because `T` is
   contravariant, existing untyped side effects still fit. All 22 runtime `is`/`as` checks in pricetrack are gone,
   along with the reified checks in `navigateToRoute` and `navigateToEvent`.
7. `SideEffectResult.plus` compares flows with `== emptyFlow()` (identity of a singleton) — fragile; model "no intents"
   with `null`.
8. `ViewModel.persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)` is never cancelled and violates the
   repo's own dispatcher rule (whitelisted). Inject a scope/dispatcher.
   **Done (Phase 3)**: `ViewModel` takes an optional `persistenceScope` (with Hilt, the app's `@ApplicationScope`) and
   no longer creates one, so the `@Suppress("InjectedDispatcher")` is gone: `CoroutinesModule` is the only remaining
   one. Save-on-clear needs both a storage and a scope. Generated screens never passed a storage to the ViewModel, and
   still don't; their overlay saves history itself.
9. Test coverage: `annotation-processor` has one scanner test, no generator tests — add `kotlin-compile-testing`
   snapshot tests of generated code; `mvi:android` has one test.
   **Done (Phase 3)**: `MviGeneratorSnapshotTest` runs the processor through kctfork on two screens (with navigation,
   a nav argument and a Hilt side-effects class; with a required initial state and no navigation) and compares all 12
   generated files with snapshots, plus a missing-`state` error case. `-PupdateSnapshots` rewrites them.
   `mvi:android` gained `ViewModel` persistence tests with the persistence-scope change. The state side effects
   receive (from before their intent was reduced, fixed while they run) is documented in the `SideEffect` KDoc and
   the README, and pinned by `SideEffectStateTest`. The MVI modules are at 0.6.0, with a `CHANGELOG.md`.

### 3. Golden sample (pricetrack)

1. **Hard-coded user strings in reducers** (`"Product deleted"`, `"Undo"`, `"Error restoring the product"` in
   `ProductListReducer`) — contradicts the strings.xml rule; the arch rule doesn't catch it. Model UI text as
   `@StringRes`/sealed message types in state.
   **Fixed in Phase 0** (plus validation messages in three form side effects, the "Since" label in product-search,
   and supermarket-detail's exception-message matching). A Konsist rule to keep it fixed is still Phase 2.
2. **`Flow<PagingData>` inside `Intent` and `UiState`.** Makes state non-comparable/non-restorable and re-maps the
   flow on every reduction. Expose paging via a dedicated stream (e.g. `cachedIn(viewModelScope)` held outside the
   reduced state) and document the pattern — this is a common question the showcase should answer well.
   **Done (Phase 4)**: a new `StateStream` (mvi core) opens a stream once per ViewModel, from the state flow and the
   ViewModel's scope, and an `@MviStream` Pane parameter receives it through a generated Hilt entry point. Product list
   and product search now page through `ProductListPagingStream` and `ProductSearchPagingStream` (which also took over
   the debounce from the Pane); their `UiState`s and `Intent`s hold no flows and no load/result intents. The pattern is
   in `feature-generation.md` ("Paged lists").
3. **String routes** (`PriceTrackRoute.X.route`). Navigation Compose 2.8+ type-safe `@Serializable` routes
   (or Navigation 3) are the current recommendation; the codegen should emit them.
   **Done (Phase 4)** with Navigation Compose's `@Serializable` routes (Navigation 3 would rewrite the whole navigation
   layer for little gain here): `@MviScreen` generates a `<Screen>Route` from the Pane's `@NavArgument` parameters, and
   the generated `<screen>Pane(navController)` registers `composable<Route>` and reads arguments with `toRoute()`.
   `PriceTrackRoute` and its string templates are gone; each form (product, supermarket, price) is now one
   destination with an optional ID instead of two string routes.
4. **Feature behaviour split across modules**: reducers are assigned in `composition/Navigation.kt`
   (`reducer = ProductListReducer`). The feature owns its reducer; composition should only wire navigation.
   Make reducer a default in generated code.
   **Done (Phase 4)**: a new `@MviReducer` on the feature's top-level `Reducer<UiState, Intent>` becomes the default
   `reducer` of the generated config and `ViewModel` factory (matched by its type; two for one screen is an error, none
   is a warning). All 13 pricetrack reducers carry it, `Navigation.kt` no longer assigns any, and `MainActivity` no
   longer passes `MainReducer` to the factory. Composition now holds only navigation side effects and initial states.
5. **`RemoteModule`**: `runBlocking` inside a Ktor pipeline interceptor (already a suspend context) and in the
   response validator; `LogLevel.ALL` logs bearer tokens in release builds; API key literal in source
   (publishable, but should come from `local.properties`/`BuildConfig` to teach the right habit).
   **Done (Phase 4)**: the interceptor and the validator call `SessionManager` directly (both already run in
   coroutines); `Logging` is installed in debug builds only, with `apikey` and `Authorization` masked; the key comes
   from `pricetrack.supabase.apiKey` in `local.properties` (or `PRICETRACK_SUPABASE_API_KEY`) as
   `BuildConfig.SUPABASE_API_KEY`, documented in `samples/pricetrack/README.md`. `SupabaseHttpClientTest` covers the
   headers and the 401 handling on a `MockEngine`.
6. `loadProducts` wraps a non-throwing `getPagedAll()` in try/catch — dead error path that teaches the wrong thing.
   **Done (Phase 4)** with the paging change: `loadProducts` is gone, as product list pages through a `StateStream`.
7. No instrumented/E2E tests and no DAO/migration tests (Room `MigrationTestHelper`), no Room schema export check.
   **Done (Phase 4)**:
   - **Schema export:** the data convention plugin applies Room's Gradle plugin, and pricetrack's version-6 schema is
     checked in under `data/schemas/`.
   - **Migrations:** `PriceTrackMigrations` holds the version and the migrations. The database is rebuilt only from
     the pre-export versions 1–5; the dead `MIGRATION_2_3` and the blanket destructive fallback are gone.
   - **`PriceTrackMigrationTest`** (Robolectric) migrates every exported schema to the current version.
   - **`AppSmokeTest`** (Robolectric, Hilt, Compose) starts `MainActivity` and goes from login to account creation.
     Pricetrack is the only app; `samples/freezertracker` holds only a stale `build/` folder.
   - **Still open:** both tests run on the JVM. An instrumented run on a device and a CI check that an existing schema
     JSON never changes are left to Phase 5.

### 4. Architecture enforcement (`library/architecture-rules`)

1. **Rules are invisible to Gradle's up-to-date checks / build cache.** The test reads source files through
   `user.dir`, but those files are not declared task inputs, so `:library:architecture-rules:test` is reported
   UP-TO-DATE / FROM-CACHE after a violating change. Declare `inputs.files(...)` or switch tools.
   **Fixed in Phase 0**: `samples/**/*.kt` and `library/**/*.kt` are now declared inputs.
2. **Line-grep is brittle** (misses wildcard imports, aliases, multi-line calls; false positives in comments).
   Replace with **Konsist** (Kotlin-aware architecture tests) for code rules.
   **Done (Phase 2)** with **Android Lint** instead of Konsist: type-resolved UAST checks in `:library:lint-rules`,
   unit-tested with `lint-tests`, run by every convention plugin (JVM modules via `com.android.lint`) and by CI's
   `./gradlew lint`. Lint tracks its inputs itself, so item 1's workaround is gone with the deleted
   `:library:architecture-rules` module. Rules: `InjectedDispatcher`, `PaneInlineIo`, `HardcodedUiText` (new:
   Panes outside previews, and Reducers) and `RawErrorMessage`, which replaces the old "no
   `AppError.Unknown(Exception("…"))` in SideEffects" rule: those messages never reach users, but nine Panes did show
   `AppError.message` for network errors, now fixed.
3. **Two rules are redundant with the module graph**: domain is a JVM module (can't import Android) and features don't
   depend on `data` (can't import it). Enforce the *dependency graph* instead with a module-graph assertion
   (e.g. `com.jraska.module.graph.assertion`: `feature -/-> feature`, `feature -/-> data`, `domain -> nothing`).
   This is the rule that actually matters in a multi-module showcase and is currently unenforced
   (nothing prevents feature→feature dependencies).
   **Done (Phase 2)** without the jraska plugin: its root-level graph walk sees nothing for unconfigured projects
   under `org.gradle.configureondemand=true`. Instead, every convention plugin registers a per-module
   `assertModuleGraph` (part of `check` and a CI step) that checks the module's own declared project dependencies
   against path-based layer rules. The root `convention.module.graph` renders the verified edges as Mermaid into the
   README, and `checkModuleGraph` fails CI if that graph is stale. The rules are unit-tested in `build-logic`.
   The two redundant grep rules (domain imports, feature → data imports) were dropped with the lint migration.

### 5. CI / release

1. ~~`build.yml` and `run-module-checks.yml` both run on every PR — duplicate minutes; pick one.~~
   **Done (Phase 0)**: kept `build.yml`; removed `run-module-checks.yml` and its unused reusable workflows
   (`static-check.yml`, `unit-test.yml`, `screenshot-test.yml`).
2. ~~`run-module-checks.yml` hard-codes `modulesWithUnitTests`; `architecture-rules` is missing.~~
   **Done (Phase 0)**: `build.yml` runs every module (no list to maintain) and has a dedicated
   "Check architecture rules" step. If CI time grows, add affected-module detection derived from the Gradle
   project graph (e.g. `dropbox/affectedmoduledetector`), never a hand-written list.
   **Done (Phase 5)**: the root `affectedModules` task maps a PR's changed files to modules and adds their
   dependents from the edges `assertModuleGraph` already publishes, so no extra plugin. Pull requests run ktlint,
   lint, tests and assemble only there; a build change (build-logic, `gradle/`, root build files, the workflow)
   runs everything, docs-only runs no module checks, and pushes to `main` stay full.
3. **Screenshots are not verified in CI.** The removed workflow only *recorded* and auto-committed
   (`continue-on-error: true`), so visual regressions were never caught; `build.yml` currently doesn't verify
   either. Add `verifyRoborazziDebug` on PRs; record only on an explicit label/comment (Phase 5).
   **Done (Phase 5)**:
   - **The tests never ran:** they're JUnit 4 and the JUnit Platform had no vintage engine, so `verifyRoborazzi`
     passed having checked nothing. The preview convention now adds the engine; 77 screenshots run in 13 modules.
   - **What they caught:** product-search's preview showed only a spinner since the paging stream change (its
     `flowOf` had no items on the first frame; now a `MutableStateFlow`), and product-form's two baselines still had
     the error text from before #149 (re-recorded).
   - **CI:** PR unit tests run with `-Proborazzi.test.verify=true` for the affected modules and upload the diffs on
     failure. The `record-screenshots` label (or a manual run) re-records only the changed screenshots with
     `verifyAndRecordRoborazziDebug` and commits them to the branch.
4. ~~**Two publish workflows both trigger on `release`** (`publish.yml`, `publish-to-maven-central.yml`) → double
   publish attempt; JDK 17 vs 21 and action versions v4 vs v6/v7 are inconsistent.~~
   **Done (Phase 0)**: kept `publish-to-maven-central.yml` (correct secrets, used for the only release), removed
   `publish.yml` (signed with a `SIGNING_KEY` secret that doesn't exist), added a manual dry run signed with a
   throwaway key, JDK 17 and checkout@v7 / setup-java@v6 / setup-gradle@v6 everywhere.
5. README says the design system is "ready for Maven Central"; it has no publishing config.
6. No `assembleRelease` / R8 job, no Android Lint (`lint` with baseline), no dependency-analysis, no Detekt.
   **Done (Phase 5)**, except Detekt (ktlint and the custom Lint checks cover style and the architecture rules):
   - **Lint:** warnings are errors. The 6 findings that predate this are in 5 modules' `lint-baseline.xml`; modules
     without findings have no baseline file. The online version checks are off (Dependabot covers updates).
   - **R8:** the app's release build shrinks code and resources, and CI's `assemble` builds it. The shrunk app,
     launched on an emulator, opens login and navigates to account creation.
   - **Dependency analysis:** the plugin runs in every module, and CI prints the affected modules' advice. It's
     advisory: 647 lines of advice, mostly from the convention bundles; failing on it needs those bundles trimmed
     first.

### 6. Docs

- ~~Stale references: `apps/pricetrack` (AGENTS.md ×5, `feature-generation.md`, `testing.md`),
  `samples/electronics` / `samples/supermarket` (don't exist), `FEATURE_GENERATION.md` (renamed).~~
  **Fixed in Phase 0.**
- Missing: a single **ADR folder** explaining the key decisions (why composition module, why custom MVI vs. a
  library, why string vs typed routes, why Room SSOT). For a showcase, the *why* is the product.
- No generated **module dependency graph** image in README.

## Improvement plan

Ordered for value / risk. Each phase is independently mergeable.

### Phase 0 — Hygiene (½ day)
- [x] Fix stale doc paths (`apps/` → `samples/`, remove electronics/supermarket, `FEATURE_GENERATION.md`).
  Also removed `design-system-bootstrap` references (docs + labeler), fixed Roborazzi task paths
  (`:library:design-system:compose:*`), listed all six convention plugins in the root README, and rewrote
  `build-logic/README.md` from the plugin sources (SDK 37, all plugins, per-layer module recipes).
  Historical plans under `docs/plans/done/` are left as written.
- [x] Remove the duplicate publish workflow; unify JDK + action versions.
  Kept `publish-to-maven-central.yml`, removed `publish.yml`, added a signed manual dry run; JDK 17 and the same
  checkout / setup-java / setup-gradle versions in every workflow.
- [x] Decide `build.yml` vs `run-module-checks.yml`; add architecture-rules to the module list.
  Kept `build.yml` (all modules, PR + main, read-only token, timeouts, main runs not cancelled, explicit
  architecture-rules step); deleted the affected-modules workflow and its reusable callers; declared the scanned
  sources as inputs of `:library:architecture-rules:test`.
- [x] Move hard-coded reducer/pane strings to resources in pricetrack.
  Validation errors are typed enums in `UiState` resolved by the Pane (price-form, product-form, supermarket-form);
  product-list snackbars carry `@StringRes` ids; supermarket-detail uses a typed `LocalType.NOT_FOUND` instead of
  matching an exception message.

### Phase 1 — Build logic that teaches (1–2 days)
- [x] Extract shared Android/Kotlin/Compose config helpers; remove duplication.
- [x] Replace `afterEvaluate` with `androidComponents.finalizeDsl` (used a lazy provider; see finding 1.2).
- [x] Fold per-module boilerplate into `convention.android.feature/data/application`; target: feature build file ≤ 10 lines.
- [x] Add `convention.publishing`; version in `gradle.properties`; make `mvi:core` a pure Kotlin module.
- [x] Drop root `subprojects {}` block.

### Phase 2 — Enforce the architecture for real (1 day)
- [x] Add module-graph assertions (feature ↛ feature, feature ↛ data, domain is a leaf) and a generated graph in README.
- [x] Migrate grep rules to Konsist; add a "no hard-coded strings in Reducer/Pane" rule. (Done with Android Lint.)
- [x] If the custom test stays, declare source dirs as task inputs. (Moot: the custom test module is deleted.)

### Phase 3 — Harden the MVI library (2–3 days, bump to 0.6.0)
- [x] Ordered intent processing + atomic `update {}`.
- [x] Navigation via buffered `Channel`; typed navigation result (no `Any`).
- [x] Per-intent typed side effects generated by KSP (remove runtime `is` checks).
- [x] Side-effect concurrency strategies (`latest` / `drop` / `queue`) and a central error hook.
- [x] Inject the persistence scope; remove `Dispatchers.IO`.
- [x] Processor snapshot tests with kotlin-compile-testing; document state-passed-to-side-effect semantics.

### Phase 4 — Golden sample polish (2 days)
- [x] Type-safe navigation routes (generated by `@MviScreen`).
- [x] Reducer owned by feature (default in generated DSL); composition only wires navigation.
- [x] Paging pattern out of `UiState`/`Intent`; document it in `feature-generation.md`.
- [x] `RemoteModule`: remove `runBlocking`, debug-only logging, key from `local.properties` → `BuildConfig`.
- [x] Room schema export + migration tests; one Compose UI/E2E smoke test per app.

### Phase 5 — CI quality gates (1 day)
- [x] Affected-module detection from the Gradle graph.
- [x] `verifyRoborazzi` on PRs; record on demand.
- [x] Android Lint with baseline, `assembleRelease` with R8, dependency-analysis plugin.

### Phase 6 — Explain the why (ongoing)
- [ ] `docs/adr/` with 5–6 ADRs for the core decisions.
- [ ] README: module graph, "how to read this repo in 15 minutes" path.
