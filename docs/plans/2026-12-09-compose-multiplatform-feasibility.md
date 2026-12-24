# Compose Multiplatform Feasibility: Desktop and Web Front Ends (2026-12-09)

Scope: how far the current monorepo (the `library/*` modules and the `samples/pricetrack` golden sample) is from
also shipping a **desktop (JVM)** or **web (Wasm)** front end built with Compose Multiplatform (CMP), while keeping the
documented architecture (MVI, local-first data, module graph rules).

## Verdict

The **architecture is ready, the build is not**. The layering is what a multiplatform app needs: a pure-Kotlin domain,
an MVI core with no Android imports, stateless `Pane(state, onIntent)` composables and path-based module rules. But
no module is Kotlin Multiplatform today. Every module is an Android library or a plain JVM module, and Hilt plus
AndroidX are baked into the code the KSP processor generates.

| Target | Estimate (one experienced developer) |
|---|---|
| Desktop (JVM) | ~9–14 person-weeks |
| Web (Wasm), on top of desktop | +5–8 person-weeks (~15–22 in total) |

Web from scratch would not be much cheaper: almost all the desktop work is a prerequisite for web.

## Current state, layer by layer

| Layer | Readiness | What ties it to Android |
|---|---|---|
| `library/mvi/core` (~1.2k lines) | 🟢 Nearly ready | Pure Kotlin and coroutines. Only `System.currentTimeMillis()` in `StateSnapshot`. Built with `kotlin.jvm`, so it needs converting to KMP. |
| `library/coroutines/core` | 🟢 Ready | Only `javax.inject`, which works on the JVM but not on web. |
| `samples/pricetrack/domain` | 🟢 Desktop / 🟡 Web | `java.math.BigDecimal` (`Product.kt`) and `System.currentTimeMillis` (`Session.kt`) are JVM-only. `androidx.paging.common` already supports every platform. |
| `library/mvi/android` | 🟡 Moderate | AndroidX `ViewModel`, `SavedStateHandle`, `NavController`. JetBrains publishes versions for every platform. `TimeTravelOverlay` uses `android.util.Log`, `SimpleDateFormat` and `LocalConfiguration`. `ViewModel.stream()` uses `synchronized`. |
| `library/mvi/annotation-processor` (`MviGenerator`, 967 lines) | 🔴 Main blocker | Generated code refers to Hilt (`EntryPointAccessors`, `@InstallIn`, `@Module`/`@Binds`), `LocalContext` and AndroidX `ViewModelProvider`. Every screen depends on it. |
| `library/design-system/compose` (26 files, ~2.4k lines) | 🟡 Moderate | Mostly plain Compose. Android-only: `Activity`/`WindowCompat` code, Coil configured with OkHttp, `res/values`. The Material 3 Expressive APIs in use (`LoadingIndicator`) must be available in the JetBrains Material 3 build, which trails Google's. |
| Features (12 modules, ~5.4k lines) | 🟡 Mostly portable | Imports are mostly `androidx.compose.*`, which keep their package names in CMP. Main costs: 198 `R.string` references to move to `Res.string`, and Hilt/`javax.inject`. Android-only code: `Parcelable` saved state (`price-form`, `product-list`), camera and barcode scanning (`product-form`), Android `Intent` (`supermarket-detail`), Credential Manager (`authentication-login`). Vico, Coil and paging-compose all have multiplatform versions. |
| `samples/pricetrack/data` (~2k lines) | 🟡 Desktop / 🔴 Web | Room, Ktor, DataStore and Paging all have multiplatform versions. WorkManager (`SyncWorker`), `android.database.sqlite` exceptions in `ErrorMapper` and Credential Manager do not. |
| `composition` / `app` | 🔴 Per platform | Hilt modules, navigation graph, theme. The navigation graph and theme can mostly move to shared code. Dependency injection and the platform entry point stay per platform. |
| `build-logic` | 🔴 Not started | No multiplatform convention plugins. AGP 9.5 needs `com.android.kotlin.multiplatform.library` for multiplatform modules. KSP must run per target. The custom lint rules (`HardcodedUiText`, `PaneInlineIo`, `InjectedDispatcher`, `RawErrorMessage`) are Android Lint checks and only partly cover shared code. |

## The four structural decisions

1. **Dependency injection.** Hilt is Android-only and appears in the generator, features, data and composition.
   Replace it with a multiplatform framework:
   - **Metro** is the closest match: compile-time like Dagger, and it can read the existing `@Inject` annotations.
   - **Koin** is simpler.

   Either way the generator must emit code for the new framework. This is the most invasive change, and it builds on
   [mvi_dependency_injection.md](mvi_dependency_injection.md).
2. **MVI on Compose Multiplatform.** Turn `mvi:android` into a `mvi:compose` module with shared code, built on
   JetBrains' `lifecycle-viewmodel` and `navigation-compose`. Type-safe routes (`toRoute()`) and `SavedStateHandle` are
   available there. The `Pane(state, onIntent)` contract doesn't change.
3. **Resources.** Move `strings.xml` into Compose Multiplatform resources and change the 198 `R.string` references to
   `Res.string`. Update the `HardcodedUiText` and `RawErrorMessage` lint rules to recognize `Res`.
4. **Ports for platform features.** In `data`, define interfaces with one implementation per platform:
   - **Sync scheduling:** WorkManager on Android, a coroutine loop on `@ApplicationScope` on desktop.
   - **Credentials:** Credential Manager on Android, WebAuthn on web, password only on desktop.
   - **Barcode scanner:** Android (and possibly iOS) only. Elsewhere the product form falls back to manual entry.

## Effort breakdown

### Desktop (JVM): ~9–14 weeks

The JVM is forgiving: `BigDecimal`, `javax.inject` and `java.text` keep working.

| Work package | Weeks |
|---|---|
| Multiplatform convention plugins, KSP per target, lint and module-graph updates (new `desktop`/`web` app layers) | 1–1.5 |
| MVI library to multiplatform, plus generator output for the new injection framework | 1.5–2.5 |
| Hilt → Metro or Koin across the app | 1–2 |
| Design system to multiplatform (Coil with a Ktor engine, theme, Material 3 version check) | 1 |
| Data: Room multiplatform with the bundled SQLite driver, Ktor engines, DataStore, desktop sync scheduler, error mapper | 1.5–2 |
| 12 features into shared code (resources, `Parcelable`, platform hooks) | 2–3 |
| Desktop shell (window, navigation, auth without passkeys, packaging) | 1 |
| Tests, CI, screenshot tests (Roborazzi supports desktop) | 1 |

### Web (Wasm): +5–8 weeks on top of desktop

- Remove every JVM-only API from shared code:
  - `BigDecimal`: use a multiplatform decimal library, or store prices as integer minor units.
  - `javax.inject`, `java.text`, `java.util`, `synchronized`.
- Ktor's JS engine, a browser sign-in flow (WebAuthn), and a sync strategy that works in a browser.
- **Offline storage is the biggest web risk.** Stable Room does not target the browser, so keeping Room as the single
  source of truth needs either a newer Room release with browser support (check its status before committing) or
  SQLDelight with its web-worker driver. A web client that only talks to the server would break the documented
  local-first architecture and needs an explicit decision.
- Compose for web is still Beta. Bundle size and load time need attention.

## Recommendation

Do **desktop first**. It forces all the structural work (build logic, dependency injection, MVI, resources, Room
multiplatform) while the JVM keeps the web-only issues out of the way. Web then becomes an extra step, and iOS would
come almost free along the way.

Before committing to the full plan, run a **2-week spike**:

1. Convert `mvi:core`, `pricetrack/domain` and the design system to multiplatform modules.
2. Move one simple feature (for example `supermarket-list`) into shared code.
3. Show it in a desktop window, backed by a fake repository.

The spike tests the riskiest pieces first: the generator changes, the choice of injection framework, and Material 3
Expressive in the JetBrains build.

## Spike results (2026-12-10, branch `spike/compose-desktop`)

### What was built

- **Tooling.** Compose Multiplatform 1.13.0 in the version catalog. Three convention plugins: `convention.kmp.compose.library`,
  `convention.kmp.feature` (both build Android via AGP's `com.android.kotlin.multiplatform.library`, plus a `desktop`
  JVM target) and `convention.desktop.application`.
- **`library/design-system/compose`** is multiplatform. All 26 files moved to `commonMain` unchanged, except:
  - Dynamic color became an `expect` function (Android 12+ only).
  - `SystemBars` moved to `androidMain`.
  - The Coil loader now takes `PlatformContext`.
  - The 3 strings moved to Compose resources.
- **`feature/supermarket-list`** is multiplatform:
  - `commonMain`: Pane, UiState, Intent, Reducer, side-effect logic, `@Preview`s.
  - `androidMain`: only the Hilt-injected `@MviSideEffects` class.
- **`samples/pricetrack/desktop`** opens the shared screen in a desktop window (`./gradlew :samples:pricetrack:desktop:run`).
  It's driven by `mvi:core`'s `DefaultStateHolder` and an in-memory repository.

### Verified

| Check | Result |
|---|---|
| Android app `assembleDebug` and the Robolectric smoke test (Hilt picks up the multiplatform feature's generated module) | ✅ |
| Feature on Android: reducer and side-effect tests, plus preview screenshots against the stored snapshots | ✅ 8/8, screenshots pixel-identical |
| Feature on desktop: reducer tests | ✅ 4/4 |
| Desktop app: shared reducer and side effects on the JVM, shared Pane rendered with Skia (light and dark) | ✅ 2/2 |
| `assertModuleGraph`, `checkModuleGraph`, build-logic tests, ktlint | ✅ |
| Design-system screenshots on the multiplatform Android target | ⚠️ 23/29 identical. The 6 `LoadingIndicator` snapshots differ by sub-pixel anti-aliasing (see finding 5). Not re-recorded. |

### Findings

1. **Desktop doesn't need `mvi:core`, `domain` or `coroutines:core` converted.** While every target runs on a JVM
   (Android and desktop), `commonMain` can use plain Kotlin/JVM modules and JVM libraries such as `javax.inject` and
   OkHttp. Converting them to multiplatform only becomes necessary with web or iOS.
2. **The MVI generator needed no changes.** KSP runs for the Android target, reads the Pane and Reducer from
   `commonMain`, and generates the same ViewModel, navigation and Hilt glue as before. Only the `@MviSideEffects` class has
   to stay in `androidMain`, because it extends a generated class. On desktop each screen needs about 40 lines of
   hand-written wiring (`SupermarketListScreen`). Generating that wiring for common code is useful, but it can wait.
3. **Hilt can stay on Android.** Its Gradle plugin needs `com.android.library`, so the multiplatform feature applies
   only Hilt's compiler (`kspAndroid`). The app's aggregation still finds the feature's module. Swapping the injection
   framework is therefore *not* a prerequisite for desktop: desktop can start with manual wiring.
4. **Material 3 Expressive works in the JetBrains build.** The design system compiled for desktop without changes
   (`LoadingIndicator`, Expressive shapes and typography). `@Preview` and `@PreviewLightDark` work in `commonMain`.
   Roborazzi's preview tests work on the multiplatform Android target unchanged. The multiplatform Material icons are
   frozen at 1.7.3, but every icon in use is there.
5. **The Compose Multiplatform version sets androidx Compose on Android.** Compose Multiplatform 1.13 brings in androidx
   Compose 1.13, newer than BOM `2026.11.01`. That needs compile SDK 37.1 or later, and it changes the `LoadingIndicator`
   rendering slightly. The full migration needs a decision: pin Compose Multiplatform to the BOM's androidx version, or
   accept the upgrade and re-record the snapshots.

   **Correction (2026-12-24, PR 0.3):** the versions were the same. Compose Multiplatform 1.13.0 and BOM `2026.11.01`
   both resolve to androidx Compose 1.13.0 and Material 3 1.5.0. The `LoadingIndicator` changes because Compose
   Multiplatform's Material 3 also raises `androidx.graphics:graphics-shapes`, which draws its shape, from 1.0.1 to
   1.1.0. With 1.0.1 forced, the migrated design system renders exactly like the old one. The difference is a few edge
   pixels, so those snapshots are re-recorded when the design system converts (PR 0.4). The version policy is in
   `gradle/libs.versions.toml`, at `composeMultiplatform`.
6. **Strings move mechanically.** `strings.xml` goes to `composeResources/values/`, and each `R.string.x` becomes
   `Res.string.x` plus one import per string. Both steps can be scripted across the 12 features.
7. **Build gotchas, all fixed on the branch:**
   - The multiplatform Android plugin needs the minor `compileSdk` set explicitly.
   - The Compose BOM must be added to `androidMain`.
   - `androidHostTest` doesn't inherit `commonMain`'s plain-JVM project dependencies.
   - ktlint lints the generated `Res` code, so `build/generated` must be excluded.
   - The README module-graph renderer ignored multiplatform configurations (`commonMainImplementation`) and silently
     dropped edges. It now counts them, with a test.
8. **The desktop app shows the Material baseline purple.** On Android the design system uses wallpaper colors
   everywhere, so its static color scheme was never branded. pricetrack's own theme lives in the Android-only
   `composition` module. A branded static scheme in shared code is part of the full migration.
9. **Custom lint rules don't run on multiplatform modules.** The multiplatform plugins don't apply `configureLint`, so
   `HardcodedUiText`, `PaneInlineIo` and the other architecture checks don't cover `supermarket-list` on the branch.
   This needs to be solved before more features move.

### Not covered by the spike

- The data layer (Room multiplatform, Ktor, DataStore, sync) and auth.
- Navigation between screens on desktop.
- `mvi:android` → JetBrains ViewModel/navigation.
- CI (desktop tasks in `affectedModules`), publishing, Dokka.
- Web.

### Revised estimate

Deferring the generator and injection-framework changes (findings 2–3) removes about 2–4 weeks from the critical path to
a first desktop app. Per-screen desktop wiring and the lint work (finding 9) add some back. The data layer, still the
largest unknown, is unchanged.

| Target | Before the spike | After the spike |
|---|---|---|
| Desktop app with hand-written wiring | 9–14 weeks | **~7–11 weeks** |
| Generated common wiring and a multiplatform injection framework (optional, any time later) | included above | +2–4 weeks |
| Web | +5–8 weeks | +5–8 weeks (unchanged: finding 1's leniency ends there) |

**Next step:** a second spike on the data layer. Run `SupermarketRepository` on Room multiplatform with the bundled SQLite
driver on desktop, keeping Android's Room schema and migrations.
