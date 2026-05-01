# Agent notes: `library/mvi/`

Custom MVI stack for Compose: **reducers**, **side effects**, **`@MviScreen`** (KSP), navigation helpers.

## Rules of thumb

- **Reducer:** pure `(state, intent) -> state`; no suspend, no I/O.
- **Side effects:** async work, repositories, validation that emits follow-up intents.
- **Pane:** rendering and forwarding intents only; avoid business rules here.

## Where to learn more

- In-repo patterns: `template/FEATURE_GENERATION.md` (presentation section and checklist).
- Usage across apps: grep for `@MviScreen` or `Reducer` under `apps/` and `samples/`.

After changing annotations or KSP processors, a clean rebuild of affected modules may be required (`./gradlew :module:kspDebugKotlin`).
