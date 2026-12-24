# Architecture review: follow-ups (2026-12-10)

What [the architecture review](done/2026-12-08-architecture-review.md) left open when Phases 0–5 were done. Finding
numbers (such as 1.4) refer to that document, which has the full reasoning. Tick an item and add a short "Done" note
when it lands, as the review did. Move this file to `done/` when it's empty.

## In progress

- [ ] **Dependency health as a gate** (5.6). The Dependency Analysis Gradle Plugin runs in every module, but CI only
  prints `projectHealth` advice: most of it comes from the convention plugins' shared bundles (biometric, credentials
  and `:library:activity-provider` in every feature, `junit` in every module). Trim the bundles, apply the remaining
  advice, then set the issues to `severity("fail")`. Also covers the `activity-provider` part of 1.4.

## Explain the why (Phase 6)

- [ ] **`docs/adr/`** with 5–6 ADRs for the core decisions. Candidates:
  - the composition module as the only dependency of an app;
  - the custom MVI framework with KSP codegen instead of an off-the-shelf library;
  - Room as the single source of truth with last-write-wins sync;
  - Detekt with our own rules (not Konsist or grep) for the architecture rules;
  - the module-graph rules enforced in Gradle;
  - affected-module CI derived from the project graph.
- [ ] **README**: a "how to read this repo in 15 minutes" path. The module graph section already exists.

## Testing

- [ ] **Guard checked-in Room schemas.** Changing an entity without bumping the database version makes the build
  silently rewrite the current version's JSON (`samples/pricetrack/data/schemas/…/6.json`), and no test can catch it.
  Add a CI step that fails when an existing schema file is modified rather than added. For example, run
  `git diff --exit-code` on `schemas/` after the build, or compare with the base branch for modified (`M`) files.
- [ ] **Smoke test on a device.** `AppSmokeTest` and `PriceTrackMigrationTest` run on Robolectric only. Run the smoke
  test as an instrumented test, for example on a Gradle managed device in CI, so it covers what the JVM can't: the
  real R8 release build, WorkManager, and Credential Manager.

## Build logic

- [ ] **Plugins apply things that don't belong** (rest of 1.4). `AndroidDataPlugin` applies dokka to sample `data`
  modules, which are never published. `AndroidLibraryPlugin` applies ksp to every Android library, whether it runs a
  processor or not.
- [ ] **Unexplained `gradle.properties` flags** (1.8). `android.uniquePackageNames=false` and
  `android.r8.strictFullModeForKeepRules=false` have no comment. Find out why each is needed and say so, or remove it.
  The second matters more now that release builds run R8.

## MVI library

- [ ] **`SideEffectResult.plus` compares flows by identity** (2.7). It still checks `== emptyFlow<Any>()` and
  `!= emptyFlow<Any>()` (`library/mvi/core/.../SideEffect.kt`), which works only because `emptyFlow()` is a
  singleton. Model "no intents" with `null`, as `Combined` already does.

## Docs

- [ ] **README overclaims publishing** (5.5). The feature list says the MVI framework *and the design system* are
  "ready for Maven Central", but only the four `library/mvi` modules apply `convention.publishing`. Either publish the
  design system or correct the line.

## Decided against

- **Detekt's own rules** (5.6): ktlint covers style. Detekt itself runs since
  [buildkt/monorepo#193](https://github.com/buildkt/monorepo/issues/193), but only for the architecture rules in
  `:library:detekt-rules`, which were Android Lint checks before.
