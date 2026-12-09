# Agent notes: `library/mvi/`

Custom MVI stack for Compose: **reducers**, **side effects**, **`@MviScreen`** (KSP), and navigation helpers.

## Rules of thumb for library consumers

- **Reducer:** Pure `(state, intent) -> state`. No suspend, no I/O, no side effects.
- **Side effects:** Async work, repositories, and navigation. Use the `plus` operator to combine intents and navigation (e.g., `SideEffectResult.Navigation(Dest) + SideEffectResult.NewIntent(Refresh)`).
- **Pane:** Rendering and forwarding intents only. Business logic belongs in Reducers/SideEffects.
- **Time-Travel:** Enabled via the `timeTravel` DSL in the generated navigation function.
- **Testing:** Both Reducers (pure state transitions) and SideEffects (async operations, validation, repository interactions) must have unit tests (e.g. `*ReducerTest.kt`, `*SideEffectsTest.kt`). See `docs/guides/testing.md`.

## Library Architecture (Internal)

If you are modifying the library itself:
- `core/`: Pure Kotlin. Contains the MVI loop, `Middleware`, and `TimeTravelDebugger`.
- `android/`: Android-specific implementations (`ViewModel`, `NavigationEvent`, `TimeTravelOverlay`).
- `annotation/`: The `@MviScreen`, `@NavArgument`, `@MviReducer`, `@MviSideEffects` and `@MviStream` definitions.
- `annotation-processor/`: KSP-based code generation.
    - `MviScanner`: Metadata extraction and validation.
    - `MviGenerator`: KotlinPoet-based file generation.
    - `MviScaffoldingProcessor`: Orchestration.
    - `MviGeneratorSnapshotTest` compares the generated code with snapshots in `src/test/resources/snapshots`. After
      an intended generator change, rewrite them with `./gradlew :library:mvi:annotation-processor:test -PupdateSnapshots`
      and review their diff.

## Where to learn more

- **Patterns:** `docs/guides/feature-generation.md` for feature-level MVI usage.
- **Testing:** Reference `library/mvi/core/src/test/` for testing the MVI loop and results.

After changing annotations or KSP processors, a clean rebuild of affected modules is required:
`./gradlew :module:kspDebugKotlin` or `./gradlew clean assemble`
