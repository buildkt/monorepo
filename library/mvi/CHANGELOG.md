# Changelog

All published MVI modules (`core`, `android`, `annotation`, `annotation-processor`) share one version.

## 0.6.0

### Breaking changes and how to upgrade

- **`core` is a plain JVM JAR** instead of an Android AAR. It has the same classes, so the coordinates stay the same.
- **Navigation is typed.**
  - `SideEffect<S, I>` is now `SideEffect<S, I, N>`, where `N` is the navigation event type (`NavigationEvent` on
    Android).
  - `SideEffectResult<I>` is now `SideEffectResult<I, N>`, and `Navigation(event: Any)` is now `Navigation<N>(event: N)`.
  - Side effects that never navigate (`sideEffect { }`, `observableSideEffect { }`, `noOpSideEffect()`) return
    `SideEffect<S, I, Nothing>`, which fits every screen.
  - Custom `Middleware` overrides take `SideEffect<S, I, *>` and `SideEffectResult<I, *>`.
- **`navigationEvents` is a `Flow`**, not a `SharedFlow`. It's backed by a buffered channel, so an event sent while
  nothing collects it is delivered later instead of dropped.
- **Generated side-effect maps are typed per intent.** Each property is an
  `IntentSideEffect<UiState, Subtype, Intent, NavigationEvent>?`, and the side effect receives its intent already
  typed. An override in an `@MviSideEffects` class spells the type arguments out:
  `sideEffect<ProfileUiState, ProfileIntent.LoadProfile, ProfileIntent> { _, intent -> … }`. In the navigation DSL
  they are inferred. `navigateToRoute` and `navigateToEvent` take `<S, T>` instead of `<S, I, reified T>`.
- **Tests must give the state holder `backgroundScope`.** `DefaultStateHolder` now has an intent consumer that runs
  for the holder's lifetime, so a test that passes the `runTest` scope itself never finishes. Run that coroutine with
  `runCurrent()` or `advanceTimeBy()`, not `advanceUntilIdle()`, which skips background work.
- **Navigation uses type-safe routes.**
  - `@MviScreen` generates a `@Serializable` `<Screen>Route` from the Pane's `@NavArgument` parameters, and the
    generated `<screen>Pane(navController) { }` registers the screen for that route. It no longer takes a `route`
    string, so one Pane is one destination.
  - Navigate with route objects: `navigateToRoute { _, intent -> ProductDetailRoute(productId = intent.productId) }`.
    `NavigationEvent.To` and `PopUpTo` take `Any`, so a route object or a string.
  - The module that compiles the generated code needs the `org.jetbrains.kotlin.plugin.serialization` plugin.
  - A `@NavArgument` must be a `String`, `Int`, `Long`, `Float` or `Boolean`, nullable or not; other types are a
    compile error instead of being read as `Parcelable`.
- **The `ViewModel` no longer creates its own persistence scope.** To keep saving time-travel history on clear, pass
  `persistenceScope` (with Hilt, the app's `@ApplicationScope` scope) along with `stateHistoryStorage`. Generated
  screens aren't affected.

### New

- **Intents are reduced one at a time, in order,** with an atomic state update. Before, concurrent intents could be
  reduced out of order or lose updates.
- **Concurrency strategies:** `.latest()`, `.dropWhileRunning()` and `.queued()` set what happens when a side effect's
  intent arrives again while a run is still going. The default is to run in parallel, as before.
- **Error hook:**
  - `Middleware.onSideEffectError` tells every middleware about an uncaught side-effect exception. `LogMiddleware`
    logs it.
  - A middleware implementing `SideEffectErrorHandler`, or built with `sideEffectErrorHandler { }`, can recover from
    the exception by returning an intent.
  - `runCatchingCancellable { }` catches errors without swallowing cancellation.
- **`@MviReducer`:** mark a feature's top-level `Reducer<UiState, Intent>` with it, and it becomes the default
  `reducer` of the generated config and `ViewModel` factory, so wiring a screen no longer needs `reducer = …`.
  Setting `reducer` still overrides it. A screen without one keeps the old do-nothing default, and the processor now
  warns about it.
- **`StateStream` and `@MviStream`:** a stream the screen shows beside its state, such as a paged list, is a
  `StateStream` the ViewModel opens once (`ViewModel.stream`) from the state flow and its own scope. An `@MviStream`
  `Flow` parameter of the Pane receives it, through a generated Hilt entry point. This keeps `Flow<PagingData>` out
  of `UiState` and `Intent`.
- **Documented side-effect state:** a side effect receives the state from before its intent was reduced, and it
  doesn't change while the side effect runs. See the README.
- **Processor snapshot tests:** the code generated for representative screens is checked in under
  `annotation-processor/src/test/resources/snapshots`, so a generator change shows up as a reviewable diff.
