# BuildKt MVI Annotations 🏷️

This module contains the annotations that power the BuildKt MVI automation. By using these annotations, you enable the KSP processor to generate the repetitive plumbing of your architecture, allowing you to focus purely on business logic.

## 🚀 Core Annotations

### `@MviScreen`
The primary entry point for the framework. Apply this to a Composable function to designate it as an MVI screen.

**Parameters:**
- `uiState`: (Required) The class of your state (e.g., `ProfileUiState::class`).
- `intent`: (Required) The sealed interface of your intents (e.g., `ProfileIntent::class`).
- `requiresInitialState`: Set to `true` if your state cannot be instantiated via a default constructor.
- `generateNavigation`: Set to `false` if you want to skip generating the `NavGraphBuilder` extension.

**Example:**
```kotlin
@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class
)
@Composable
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit
) { ... }
```

---

### `@NavArgument`
Declares a navigation argument. Each `@NavArgument` parameter of an `@MviScreen` Composable becomes a property of the screen's generated type-safe route, and the generated navigation function passes it back to the Pane. Supported types are `String`, `Int`, `Long`, `Float` and `Boolean`, nullable or not; a nullable argument defaults to `null` in the route. Pass an ID and load the rest, rather than a whole object.

**Example:**
```kotlin
@MviScreen(...)
@Composable
fun UserDetailsPane(
    state: UserUiState,
    onIntent: (UserIntent) -> Unit,
    @NavArgument userId: String, // Generates @Serializable data class UserDetailsRoute(val userId: String)
) { ... }

// Navigate with the route object:
navigateToRoute { _, intent -> UserDetailsRoute(userId = intent.userId) }
```

---

### `@MviReducer`
Marks the screen's reducer so the feature owns it. Put it on a top-level `Reducer<UiState, Intent>` property: the processor matches it to the `@MviScreen` with those types and makes it the default `reducer` of the generated config and `ViewModel` factory, so the navigation DSL doesn't need `reducer = …`. Setting `reducer` in the DSL still overrides it. Without one, the generated default ignores every intent and the processor warns.

**Example:**
```kotlin
@MviReducer
val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent ->
    when (intent) { /* … */ }
}
```

---

### `@MviSideEffects`
Enables decoupled, injectable side effects for complex features. Annotating a class with this triggers the generation of Hilt bindings.

**Example:**
```kotlin
@MviSideEffects(uiState = ProfileUiState::class)
class ProfileSideEffects @Inject constructor(
    private val repository: UserRepository
) : ProfileSideEffectMap {
    override val loadUser = sideEffect { _, _ ->
        val user = repository.fetchUser()
        ProfileIntent.OnUserLoaded(user.name)
    }
}
```

---

### `@MviStream`
Feeds a `Flow<T>` parameter of the Pane from a `StateStream<UiState, T>`, so a stream such as a paged list stays out of the reduced state. The stream class needs an `@Inject` constructor: the generated navigation code gets it from a generated Hilt entry point (`<Screen>StreamEntryPoint`) and opens it once per ViewModel. A class that isn't a `StateStream` is a compile error.

**Example:**
```kotlin
fun ProductListPane(
    state: ProductListUiState,
    onIntent: (ProductListIntent) -> Unit,
    @MviStream(ProductListPagingStream::class) products: Flow<PagingData<ProductUiState>>,
)
```

---

## 🛠 Why Annotations?
BuildKt MVI uses a **compile-time code generation** strategy (via KSP). This approach offers several advantages:
1. **Zero Runtime Overhead**: No reflection is used at runtime.
2. **Type Safety**: Errors are caught during compilation rather than at runtime.
3. **Reduced Boilerplate**: The processor writes hundreds of lines of ViewModel, Factory, and Navigation code that you would otherwise have to maintain.
4. **Agent Friendly**: The declarative nature of annotations makes it extremely easy for AI agents to understand your code's structure and generate new features accurately.

For more information, visit the [Main BuildKt MVI README](../README.md).
