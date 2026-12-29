# Plan: Desktop Support for PriceTrack, Built as a Showcase (2026-12-10)

Builds on [2026-12-09-compose-multiplatform-feasibility.md](2026-12-09-compose-multiplatform-feasibility.md) and the
spike on branch `spike/compose-desktop`. It supersedes the spike's draft migration plan
(`2026-12-10-kmp-desktop-migration-plan.md` on that branch), keeping its per-feature breakdown but changing two things:

- **Where the work lands:** on the base branch `feature/compose-multiplatform`, not straight on `main`.
- **What "done" means:** not only "pricetrack runs on desktop", but a desktop app that shows off what the architecture
  buys you. This monorepo is a showcase, so the desktop app is one too.

## Goal

pricetrack runs as an Android app and a desktop (JVM) app from the same feature, domain and data code. The architecture
in `AGENTS.md` (MVI, local-first Room with background sync, module rules, machine-checked guardrails) holds on both.

Someone opening the repository should be able to:

1. **Download and run it**: a packaged desktop app from a GitHub release, without building anything.
2. **See that it feels native**: resizable multi-pane layout, menu bar, keyboard shortcuts, context menus, drag and drop.
   Not a phone screen in a window.
3. **See what is shared and how**: the same reducer, side effects, repository and Room database driving both apps, with
   the platform seams small, named and documented.
4. **Copy the approach**: a guide that explains how to build a multiplatform feature in this repository, and agents that
   can follow it.

Non-goals: web (Wasm) and iOS. The plan keeps both possible and doesn't block them.

## How the branch works

**Update (2026-12-24):** the base branch is merged into `main` (#174) and deleted, earlier than the end of milestone 0.
PRs in this plan now target `main` directly, stacked where they depend on each other. The rest of this section describes
how it worked until then; the advice on migrating features late still applies.

- `feature/compose-multiplatform` is the base branch. Every PR in this plan targets it, not `main`.
- It is rebased on `main` regularly (at least weekly, and before any milestone demo), then force-pushed with
  `--force-with-lease`. After a rebase, open PRs into it are rebased on the new tip.
- **Squash-merge** PRs into the base branch. Each PR becomes one commit, so rebasing stays a replay of a short, linear
  list. (A plain `git rebase` drops merge commits.)
- Enable `git rerere` locally. The same conflict between main and the base branch then only has to be resolved once.
- CI already checks PRs into any branch (`build.yml`). Add `feature/compose-multiplatform` to its `push` trigger so the
  branch is checked after every rebase too.

**The main rebase risk is file moves.** Migrating a feature moves every file in it to `commonMain`. Any later change to
that feature on `main` then conflicts on the next rebase. Two rules keep this small:

1. Migrate features late (milestone 3), in quick waves, and pick features with no open work on `main`.
2. Merge the base branch into `main` at a milestone boundary, once its build and tests pass on `main`'s CI. Milestone 0
   is the first good candidate, because it changes no feature. A merge to `main` is a decision for that moment (see
   "Decision gates"), not something this plan assumes.

## Showcase principles

These apply to every milestone and are what reviewers check for, beyond "it works":

1. **Native on each platform.** Shared screens adapt to the window: one pane on a phone, list and detail side by side
   on a wide window. Desktop gets desktop affordances (menu bar, shortcuts, hover, right-click, scrollbars). Android
   phones see no change; Android tablets and foldables get the wide layout for free.
2. **Sharing is visible.** Each shared module says which source sets it has and why. Platform code is behind an
   interface in `domain` with one implementation per platform, never `if (isAndroid)`.
3. **Guardrails cover shared code.** Lint rules, the module graph check, screenshot tests and smoke tests run on both
   platforms. "The architecture is enforced" stays true for the new code.
4. **Every milestone ends with a demo.** Something runnable, with screenshots in the PR. The README's desktop section
   grows with each milestone.
5. **Documented as it goes.** Guides and `AGENTS.md` files are updated in the PR that introduces the pattern, not at
   the end.

## Milestones

```mermaid
graph LR
    M0["M0 Foundation<br/>themed window + design-system showcase"] --> M1["M1 Vertical slice<br/>supermarkets on real data"]
    M1 --> M2["M2 Adaptive shell<br/>rail + list/detail"]
    M2 --> M3["M3 All features<br/>migration waves"]
    M3 --> M4["M4 Desktop idioms<br/>menus, shortcuts, drag & drop"]
    M2 --> M5["M5 MVI on desktop<br/>generated wiring + DevTools"]
    M4 --> M6["M6 Ship<br/>packages, tests, docs"]
    M5 --> M6
```

### M0: Foundation (~2 weeks)

Bring the spike's infrastructure over in reviewable pieces. No feature changes.

| PR | Content | Done when |
|---|---|---|
| 0.1 Build logic | `convention.kmp.compose.library`, `convention.kmp.feature`, `convention.desktop.application` from the spike. Module graph maps `:samples:<app>:desktop` to the composition layer (it is its own composition root) and counts multiplatform configurations. ktlint skips `build/generated`. README "Convention Plugins" table. | Build-logic tests pass. |
| 0.2 Lint on shared code | Run Android Lint and `:library:lint-rules` on multiplatform modules (spike finding 9). `HardcodedUiText` and `RawErrorMessage` recognize `Res.string`. | A deliberate violation in `commonMain` fails `./gradlew lint`. |
| 0.3 Compose versions | **Decided:** the BOM leads, and Compose Multiplatform stays on the same androidx minor version. They already match, so no version changes. Only the `LoadingIndicator` snapshots need re-recording, in 0.4 (see the correction to spike finding 5). Every multiplatform module gets the BOM on Android. The bump rule is in the version catalog, and Dependabot bumps both together. | A shared module resolves to the same androidx Compose on Android as the Android-only modules. |
| 0.4 Design system | Design system to multiplatform as in the spike. pricetrack's colors move from the Android-only `composition` to the design system, as the `Emerald` palette with a light and a dark scheme (finding 8); the Android app stays light only. | Design-system screenshots pass on Android, with only the `LoadingIndicator` ones re-recorded. |
| 0.5 Desktop shell and CI | `samples/pricetrack/desktop` with the theme, an app icon, window title and remembered window size and position. The window has a placeholder until M1 brings the first screen. CI needed no change: `affectedModules`, `lint`, `test` and `assemble` cover desktop modules. | A PR touching a multiplatform module runs Android and desktop checks. |
| 0.6 Design-system showcase on desktop | Split `:library:design-system:showcase` into `showcase:shared` (`convention.kmp.compose.library`: the 8 showcase panes, `ShowcasePane` and the navigation, in `commonMain`), `showcase:android` (today's app, reduced to `ShowcaseActivity`) and `showcase:desktop` (`convention.desktop.application`). AGP's multiplatform plugin only builds libraries, hence the split. On desktop the home list becomes a sidebar next to the selected pane, with a light/dark toggle in the window. | `./gradlew :library:design-system:showcase:desktop:run` shows every component. The Android showcase is unchanged. Done; the shared panes also get screenshot tests, which they had none of. |

**CI runs multiplatform tests since PR 0.4.** CI runs the `test` task, which multiplatform modules don't have by
default, so the convention plugin registers one that depends on `allTests`. The Record screenshots workflow uses
`verifyAndRecordRoborazzi`, because multiplatform modules have no `…Debug` tasks either. Without both, the design
system's screenshots would have stopped being checked without any failure.

**Images on desktop (checked in 0.5):** Coil 3.6.3 is built against Skiko 0.150.1 and Compose Multiplatform 1.13.0 brings
0.156.1, so the build warns. Loading works all the same: `CoilImageLoaderTest` fetches and decodes a PNG and an SVG.

**Demo:** the design-system showcase runs on desktop and Android from one set of panes, showing Material 3 Expressive
on desktop unchanged. It needs nothing from pricetrack, so it is also the first thing the base branch can show.

### M1: Vertical slice on real data (~3 weeks)

Prove the hardest part, the data layer, on the smallest feature set: supermarket list, detail and form.

1. **Room multiplatform spike (3–5 days).** `SupermarketRepository` on Room multiplatform with the bundled SQLite driver
   on desktop, keeping the exported schemas and `PriceTrackMigrations`. Migration tests run on both targets. If this
   fails, stop and take the SQLDelight decision gate before going further.

   **Done, it works.** Both targets generate the checked-in schema, and the same checks pass on Android's SQLite and the
   bundled one: offline changes, full-text search, foreign keys, and the migration from version 6 to 7.
   `SupermarketRepository` itself followed in 2.4, as it also needs `SyncManager`.
2. **`data` to multiplatform**, one PR each:
   1. Entities, DAOs, mappers to `commonMain`; Room KSP per target. **Done with step 1**, as `convention.kmp.data`.
      `openPriceTrackDatabase` takes the file; step 3 passes the OS app-data directory.
   2. Ktor with the OkHttp engine on both JVM targets. `RemoteModule`'s auth interceptor and debug-only, masked logging
      stay as they are. **Done:** `priceTrackApiClient` and the data sources are in `commonMain`, with the engine. The
      client reads the session through `SessionStore`, which 2.3 implements for desktop. The Open Food Facts client is
      still built in `RemoteModule`; it moves with the product screens (M3).
   3. `SessionManager` on multiplatform DataStore. Tokens on desktop go to the OS credential store, not a plain file
      (decision gate). **Done:** the credential store holds a random key, and the tokens are encrypted with it in the
      DataStore file, as Windows limits an entry to 2,560 bytes. Tried on Windows only; macOS and Linux still need a run.
      Step 3 must handle `TokensUnavailableException` (the key can't be read): ask to sign in, but don't treat it as
      signed out, which deletes the local database. `AuthRepositoryImpl` also clears it before saving a new session.
   4. Sync: a `SyncScheduler` interface. WorkManager `SyncWorker` on Android; on desktop a coroutine loop on
      `@ApplicationScope`, triggered at start, on an interval and when the network comes back. `SyncManager` and
      `ConflictResolver` move unchanged. **Done:** a JVM can't tell when the network comes back, so
      `DesktopSyncScheduler` tries again after a failure, at most a minute apart. Repositories ask `SyncScheduler` for a
      sync; `SyncManager` only runs it. The sync tests run on both databases. Step 3 must launch
      `DesktopSyncScheduler.run()` once.
   5. `ErrorMapper` maps Android's `SQLiteException` and the bundled driver's equivalent in one place. **Done with 2.4**,
      as `SupermarketRepository` needs it. The bundled driver gives SQLite's result code only in the message.
   6. API key on desktop from the same `local.properties` / environment variable, into a generated constant. **Done** for
      the API's address, the only setting left: pricetrack's own server needs no key. By default it's
      `http://localhost:8080/`. Step 3 passes it to `priceTrackApiClient` and must log requests only when not packaged.
3. **Desktop composition root.** Manual wiring in `samples/pricetrack/desktop`: database, repositories, dispatchers.
   Hilt stays on Android (spike finding 3).
4. **Migrate `supermarket-list`, `supermarket-detail`, `supermarket-form`** (track A wave 1 below). `supermarket-detail`
   opens maps through `LocalUriHandler` instead of an Android `Intent`.

**Demo:** create a supermarket on desktop while offline, go online, watch it sync, see it on the phone.

### M2: Adaptive shell (~1.5 weeks)

The point where the desktop app stops looking like a phone app.

- Shared navigation graph in `commonMain`, built on JetBrains' `navigation-compose`, replacing the per-screen desktop
  wiring with real navigation.
- Top-level destinations in a `NavigationSuiteScaffold` (from the multiplatform `material3-adaptive` artifacts): bottom
  bar on phones, navigation rail on wide windows.
- List-detail screens (supermarkets, later products) in a `ListDetailPaneScaffold`: two panes side by side when the
  window is wide, normal navigation when it is narrow. Resizing the desktop window switches live.
- Screenshot tests at phone and desktop widths.
- The same layouts on Android tablets and foldables, verified on a tablet emulator.

**Demo:** resize the window from phone width to full screen and watch the layout reflow; the same build on an Android
tablet.

### M3: Remaining features (~3 weeks, in waves)

One PR per feature, mechanical where possible (the steps can be scripted):

1. Switch to `convention.kmp.feature`.
2. Move `src/main/kotlin` to `src/commonMain/kotlin`, strings to `src/commonMain/composeResources/values/`, the
   manifest to `src/androidMain/`.
3. `R.string.x` → `Res.string.x`.
4. Side-effect logic into plain functions in `commonMain`; the Hilt `@MviSideEffects` class stays in `androidMain`
   until M5.
5. Tests to `commonTest`; tests that need generated or Hilt classes to `androidHostTest`.
6. Add the screen to the shared navigation graph and, where it is a list or detail, to the adaptive panes.

**Done when** for each feature: Android smoke test passes, Android screenshots unchanged, tests run on both targets,
lint is clean, the screen works on desktop.

| Wave | Features | Seams to add |
|---|---|---|
| 3a: UI only | `account-menu`, `account-detail`, `authentication-create` | None |
| 3b: Paging and charts | `product-list`, `product-search`, `product-detail` | Vico 3.x and paging-compose are multiplatform. `product-list` returns results through `Parcelable` saved state: replace with `@Serializable` results on the multiplatform `SavedStateHandle` (one shared seam, also used by `price-form`). |
| 3c: Forms | `price-form` | The saved-state seam from 3b |
| 3d: Device capabilities | `authentication-login`, `product-form` | `CredentialStore` (Credential Manager on Android, password on desktop). `ImagePicker` (photo picker and camera on Android, file chooser on desktop). `BarcodeScanner` (ML Kit on Android; on desktop the field is typed or pasted, the scan button hidden). Interfaces in `domain`, implementations per platform. |

**Demo:** the whole app on desktop: sign in, browse products with price-history charts, add a price.

### M4: Desktop idioms (~1.5 weeks)

The features that make it a desktop showcase rather than a port. Each one is an `expect`/`actual` or a `desktopMain`
addition; none changes a reducer.

| Feature | Detail |
|---|---|
| Menu bar | File (New product, New supermarket, Sync now, Quit), Edit, View, Help (About, open the GitHub repository). Menu items send the same intents the buttons do. |
| Keyboard shortcuts | `Ctrl/Cmd+N` new item, `Ctrl/Cmd+F` focus search, `Ctrl/Cmd+S` save a form, `Esc` close detail or dialog, `Ctrl/Cmd+R` sync, arrow keys move through lists. Shown in menus and tooltips. |
| Pointer affordances | Hover states, tooltips on icon buttons, right-click context menus on list items (Edit, Delete), visible scrollbars, pointer cursor on clickable items. |
| Drag and drop | Drop an image file onto the product form to set the product photo. |
| Sync status | Status in the window (last sync, pending changes count), driven by `SyncManager` state. |
| Notifications | Optional: a system notification when a tracked price drops after a sync. Only if it fits the existing domain without new rules. |

Shortcuts and menu items are declared in shared code as data (label, key, intent) and rendered per platform, so the
pattern is reusable and testable.

**Demo:** a short recording using the app with the keyboard only.

### M5: MVI on desktop (~2–4 weeks, can run alongside M3–M4)

Until this lands, each desktop screen needs about 40 lines of hand-written wiring. Removing that is what makes the MVI
library itself a multiplatform showcase.

1. **`mvi:compose`**: multiplatform successor of `mvi:android` on JetBrains' `lifecycle-viewmodel` and
   `navigation-compose`. `mvi:android` stays as a thin compatibility layer.
2. **Generator** emits `commonMain` code (ViewModel, `@Serializable` route, `NavGraphBuilder` extension). The injection
   part sits behind a small `SideEffectsProvider`.
3. **Injection decision gate:** Hilt on Android plus a generated provider on desktop, or Metro/Koin everywhere. Decide
   with measurements from step 2.
4. **MVI DevTools window.** On desktop, the `TimeTravelOverlay` becomes a separate window: a live timeline of intents
   and states for the focused screen, with step back and forward. This is the most direct way to show what the MVI
   library does, and the desktop has the room for it.
5. Remove the hand-written desktop wiring feature by feature.

**Demo:** open DevTools next to the app, add a price, scrub back through the states.

### M6: Ship (~1.5 weeks)

- **Packaging:** `compose.desktop` native distributions (MSI, DMG, DEB) of pricetrack and the design-system showcase,
  with app icons, version from Git, and R8/ProGuard rules for the desktop builds.
- **Release job:** a workflow that builds the packages on their runners and attaches them to a GitHub release.
  Unsigned to start; signing and notarization are a decision gate.
- **Tests:** a desktop smoke test, the counterpart of the Robolectric one: start the app on a temporary database and open
  every screen once. Desktop screenshot tests for the main screens at two window sizes.
- **Docs:**
  - `docs/guides/multiplatform.md`: source sets, where platform code goes, the seam pattern, desktop wiring, how to
    run and package. Linked from `feature-generation.md`.
  - `feature-generation.md`, root and `samples/` `AGENTS.md`, spec template: new features use
    `convention.kmp.feature` (this part lands right after M1, not here, so new features stop adding migration work).
  - README: a "Desktop" section with screenshots at phone and desktop widths, a download link, and the module graph
    showing the `desktop` app module.
  - The feasibility study's "Spike results" gets a short "Outcome" section linking to this plan's results.

**Demo:** download the release on a clean machine, install, run.

## Decision gates

| Gate | When | Options |
|---|---|---|
| Compose version policy | M0, PR 0.3 | **Decided:** the BOM leads; Compose Multiplatform stays on the same androidx minor version |
| Lint on shared code | M0, PR 0.2 | **Decided:** Android Lint on both targets, through the `com.android.lint` plugin. The architecture rules have since moved to Detekt, so they no longer depend on Android tooling ([buildkt/monorepo#193](https://github.com/buildkt/monorepo/issues/193)). |
| First merge of the base branch into `main` | End of M0 | Merge (recommended: no feature changed yet) or keep everything on the base branch |
| Desktop database | M1, step 1 | **Decided:** Room multiplatform, with the bundled SQLite driver on desktop |
| Desktop token storage | M1, step 2.3 | **Decided:** an encrypted file, with its key in the OS credential store (Windows Credential Manager, macOS Keychain, Secret Service) through `java-keyring` |
| Injection framework | M5, step 3 | Hilt plus a provider, Metro, or Koin |
| Code signing | M6 | Unsigned releases, or signing certificates and macOS notarization |
| Web | After M6 | A separate plan: `BigDecimal`, `javax.inject`, OkHttp and browser storage stop working, and Detekt can't resolve types in web-only source sets, so most architecture rules skip them |

## Effort

| Milestone | Focused effort |
|---|---|
| M0 Foundation | ~2 weeks |
| M1 Vertical slice on real data | ~3 weeks |
| M2 Adaptive shell | ~1.5 weeks |
| M3 Remaining features | ~3 weeks |
| M4 Desktop idioms | ~1.5 weeks |
| M5 MVI on desktop | ~2–4 weeks |
| M6 Ship | ~1.5 weeks |
| **Total** | **~14.5–16.5 weeks** |

Compared with the spike's 9–12 weeks for a plain port, the extra ~4–5 weeks are the showcase work: the adaptive shell,
desktop idioms, generated wiring with DevTools, the design-system showcase on desktop, and release packaging. M5 can be dropped or postponed if
time is short; the app still ships with hand-written wiring.

## First steps

1. PR 0.1 (build logic) into `feature/compose-multiplatform`, taken from the spike branch.
2. Decide the Compose version policy (0.3). Done: only the `LoadingIndicator` snapshots need re-recording, in 0.4.
3. Start the Room multiplatform spike (M1 step 1) early, in parallel with M0. It is the largest unknown and depends only
   on PR 0.1.
4. ~~Add `feature/compose-multiplatform` to the `push` trigger in `build.yml`.~~ Not needed: the branch is merged.
