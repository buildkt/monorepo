# BuildKt MVI 🚀
**The Agent-Experience (AX) Focused MVI framework for Jetpack Compose.**
[![Maven Central](https://img.shields.io/maven-central/v/com.buildkt.mvi/core)](https://search.maven.org/search?q=g:com.buildkt.mvi)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![Kotlin](https://img.shields.io/badge/kotlin-2.0.0-blue.svg?logo=kotlin)](http://kotlinlang.org)

BuildKt MVI is an opinionated, highly-decoupled MVI (Model-View-Intent) framework for Android, built from the ground up for Jetpack
Compose and **AI-assisted development**. Its goal is simple: to let you build scalable, testable applications by eliminating nearly all
the repetitive code associated with the MVI pattern.

---

## ✨ Why BuildKt MVI?
In modern Android development, MVI is the "gold standard" for predictability and testability. However, it often comes with a tax:
hundreds of lines of boilerplate for ViewModels, Factories, StateFlows, and Navigation wiring.

BuildKt MVI uses a powerful **KSP Annotation Processor** to automate the plumbing.

### The "AX" (Agent Experience) Advantage 🤖
We believe the future of coding is collaborative with AI. BuildKt MVI is designed to be **Agent-Friendly**:
- **Declarative Structure**: Clear separation of `UiState`, `Intent`, and `Reducer` makes it easy for LLMs to understand and generate features.
- **Zero Plumbing**: Agents don't need to worry about Dagger/Hilt ViewModel injection or NavGraph wiring—it's all generated.
- **Strict Logic Isolation**: Pure Reducers and isolated SideEffects mean less room for "hallucinated" side effects in the UI layer.

### Comparison: Manual vs. BuildKt MVI
| Task | Without BuildKt MVI | With BuildKt MVI |
| :--- | :--- | :--- |
| **ViewModel** | ❌ Manual subclassing & injection | ✨ Auto-Generated |
| **Factory** | ❌ Manual `ViewModelProvider.Factory` | ✨ Auto-Generated |
| **Navigation** | ❌ Manual `NavGraphBuilder` boilerplate | ✨ Auto-Generated DSL |
| **State Flow** | ❌ Manual `StateFlow` & `collectAsState` | ✨ Handled by framework |
| **Business Logic** | ⚠️ Often leaked into ViewModel | ✅ Pure Reducer & SideEffects |

---

## 📦 Installation
Add the `mavenCentral()` repository to your `settings.gradle.kts` and add the dependencies to your feature module:

```kotlin
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    // Core MVI & Android helpers
    implementation("com.buildkt.mvi:android:0.6.0")

    // KSP Annotation Processor
    ksp("com.buildkt.mvi:annotation-processor:0.6.0")
}
```

Upgrading from 0.5? [CHANGELOG.md](CHANGELOG.md) lists the breaking changes and what to change.

---

## 🚀 Quick Start

### 1. Define State & Intents
```kotlin
data class ProfileUiState(
    val isLoading: Boolean = false,
    val name: String = "",
    val error: String? = null
)

sealed interface ProfileIntent {
    data object LoadProfile : ProfileIntent
    data class OnProfileLoaded(val name: String) : ProfileIntent
    data class OnError(val message: String) : ProfileIntent
}
```

### 2. Annotate Your Screen
Apply `@MviScreen` to your Composable. The processor will generate a `ProfileViewModel`, a `profilePane` navigation extension and a type-safe `ProfileRoute` (a `@Serializable` class with one property per `@NavArgument` parameter).

```kotlin
@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class
)
@Composable
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
) {
    LaunchedEffect(Unit) { onIntent(ProfileIntent.LoadProfile) }

    if (state.isLoading) CircularProgressIndicator()
    else Text("User: ${state.name}")
}
```

### 3. Write the Reducer
The reducer, a pure function from state and intent to the next state, lives in the feature. `@MviReducer` makes it
the screen's default, so whoever wires navigation doesn't have to know it:

```kotlin
@MviReducer
val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent ->
    when (intent) {
        is LoadProfile -> state.copy(isLoading = true)
        is OnProfileLoaded -> state.copy(isLoading = false, name = intent.name)
        is OnError -> state.copy(isLoading = false, error = intent.message)
    }
}
```

### 4. Wire with Generated DSL
In your `NavHost`, use the generated extension function to connect the screen. Setting `reducer` here overrides the
`@MviReducer` default.

```kotlin
NavHost(navController, startDestination = ProfileRoute) {
    profilePane(navController) {
        // Suspending logic for API calls
        sideEffects {
            loadProfile = sideEffect { _, _ ->
                val user = repository.getUser() // Suspend call
                OnProfileLoaded(user.name)     // Dispatch new intent
            }
        }
    }
}
```

### 5. Advanced: Decoupled Side Effects (Hilt)
For larger features, you can move side effects into a separate class and use the `@MviSideEffects` annotation to enable Hilt injection.

```kotlin
@MviSideEffects(uiState = ProfileUiState::class)
class ProfileSideEffects @Inject constructor(
    private val repository: ProfileRepository
) : ProfileSideEffectMap() {
    override val loadProfile = sideEffect<ProfileUiState, ProfileIntent.LoadProfile, ProfileIntent> { _, intent ->
        val user = repository.getUser(intent.userId) // `intent` is already a LoadProfile: no cast
        ProfileIntent.OnProfileLoaded(user.name)
    }
}
```
The processor will automatically generate the `ProfileSideEffectMap` class and a Hilt module to bind your implementation.
Each of its properties is typed to one intent subtype (`IntentSideEffect<ProfileUiState, ProfileIntent.LoadProfile, …>`),
so a side effect receives its intent typed. An override needs the type arguments spelled out, as above; in the navigation
DSL's `sideEffects { }` block they are inferred. A `sideEffect<S, I>` written for all intents still fits any entry.

---

## 🛠 Core Components

### `Reducer<S, I>`
A pure functional interface: `(State, Intent) -> State`. It is the **only** place where state is modified.
It must be free of side effects to ensure $100\%$ predictability.

### `SideEffect<S, I, N>`
Handles asynchronous work. `N` is the navigation event type (`NavigationEvent` on Android); the helpers below that
never navigate return `SideEffect<S, I, Nothing>`, which fits any screen's map.
- `sideEffect { ... }`: One-shot async operations (API, DB).
- `observableSideEffect { ... }`: Long-running streams (WebSockets, Flow).
- `navigateToRoute { state, intent -> ... }` / `navigateToEvent { ... }`: navigation events, with `intent` typed to
  the entry's intent subtype.

`IntentSideEffect<S, T, I, N>` is the same for one intent subtype `T`; `SideEffect<S, I, N>` is the case where `T`
is all of `I`.

#### Which state a side effect receives
The state from **before** the reducer handled the triggering intent, and it doesn't change while the side effect
runs. If a reducer sets `query = intent.text` for `QueryChanged`, the side effect for that intent still sees the
previous query: read `intent.text` instead. State from later intents never shows up mid-run either; pass what a
long-running side effect needs through its intent.

#### Concurrency
By default, side effects for the same intent type run in parallel. Choose a strategy when that's wrong:
- `.latest()`: a new run cancels the one in progress (search-as-you-type).
- `.dropWhileRunning()`: a new run is ignored while one is in progress (a double-tapped "save").
- `.queued()`: runs wait for each other, in arrival order.

```kotlin
override val triggerSearch = triggerSearch(productRepository).latest()
```

#### Errors
Catch the errors you expect in the side effect and turn them into a result intent. `runCatchingCancellable { }`
helps: unlike `runCatching`, it never swallows cancellation. For the rest:
- Every middleware hears about an uncaught side-effect exception through `onSideEffectError` (`LogMiddleware`
  logs it).
- A middleware implementing `SideEffectErrorHandler` recovers from it instead of letting it crash the app:
  ```kotlin
  middlewares += sideEffectErrorHandler { _, _ -> ProfileIntent.ShowGenericError }
  ```
  Without one, the exception propagates as before.

### `Navigation DSL`
Navigation is decoupled from the UI. Side effects can return `NavigationEvent`s (type-checked: anything else does not
compile), which are collected at the screen level. Events emitted while the screen is not collecting, e.g. during a
configuration change, are buffered and delivered once when it collects again:
```kotlin
sideEffects {
    loginSuccess = navigateToRoute { _, _ -> HomeRoute }
    goBack = navigateToEvent(NavigationEvent.PopBack)
}
```

`navigateToRoute` takes a route object: the `<Screen>Route` generated for the destination, such as
`ProductDetailRoute(productId = intent.productId)`. `NavigationEvent.To` and `PopUpTo` accept those objects too.

### `StateStream<S, T>` and `@MviStream`
Some things a screen shows aren't state: a paged list is a `Flow<PagingData<…>>`, which can't be compared, restored by
time travel or re-mapped on every reduction. A `StateStream` opens such a flow once per ViewModel, from the screen's
state flow and a scope that lives as long as the ViewModel (`cachedIn(scope)`). An `@MviStream(MyStream::class)`
`Flow<T>` parameter of the Pane receives it: the generated code gets `MyStream` from Hilt (it needs an `@Inject`
constructor) and opens it through `ViewModel.stream`, which keeps the same flow across recompositions and
configuration changes.
```kotlin
class SearchResults @Inject constructor(private val repository: Repository) :
    StateStream<SearchUiState, PagingData<Item>> {
    override fun open(state: StateFlow<SearchUiState>, scope: CoroutineScope) = state
        .map { it.query }
        .distinctUntilChanged()
        .flatMapLatest { query -> repository.search(query) }
        .cachedIn(scope)
}

fun SearchPane(state: SearchUiState, onIntent: (SearchIntent) -> Unit, @MviStream(SearchResults::class) results: Flow<PagingData<Item>>)
```
`docs/guides/feature-generation.md` has the full paging pattern.

### 🕒 Time-Travel Debugging
One of the most powerful features of BuildKt MVI is the built-in time-travel debugger. It allows you to:
- **Inspect State History**: View a list of all state transitions and the intents that caused them.
- **State Diffing**: Automatically highlights what changed between states.
- **Jump to State**: Tap any point in history to restore the UI to that exact state.
- **Scrubbing**: Use the toolbar to navigate step-by-step through the application's timeline.

To enable it, simply configure the `timeTravel` DSL in your navigation:
```kotlin
profilePane(navController) {
    timeTravel {
        enable = true
        maxHistorySize = 100 // Keep the last 100 snapshots
    }
}
```

---

## 🧪 Testing

Testing MVI features becomes trivial because the logic is isolated from the Android framework.

```kotlin
@Test
fun `when LoadProfile intent, state should be loading`() {
    val initialState = ProfileUiState()
    val newState = reducer.reduce(initialState, ProfileIntent.LoadProfile)

    assertTrue(newState.isLoading)
}
```

---

## 🗺 Roadmap
- [x] KSP-based code generation.
- [x] Navigation DSL with `SavedStateHandle` support.
- [x] Time-Travel Debugger
- [ ] Kotlin Multiplatform (KMP) support.
- [ ] Time-Travel Debugger IntelliJ Plugin.
- [ ] Automated snapshot testing for state transitions.

## 🤝 Contributing
Contributions are welcome! Please read `CONTRIBUTING.md` in the root of the monorepo before submitting a PR.

## 📄 License
BuildKt MVI is licensed under the **Apache License 2.0**. See [LICENSE](../../LICENSE) for more information.
