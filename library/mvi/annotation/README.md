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
Automates the extraction of navigation parameters. Mark any parameter in an `@MviScreen` Composable with this annotation, and the framework will handle the `SavedStateHandle` retrieval for you.

**Example:**
```kotlin
@MviScreen(...)
@Composable
fun UserDetailsPane(
    state: UserUiState,
    onIntent: (UserIntent) -> Unit,
    @NavArgument userId: String // Automatically extracted from route "user/{userId}"
) { ... }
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

## 🛠 Why Annotations?
BuildKt MVI uses a **compile-time code generation** strategy (via KSP). This approach offers several advantages:
1. **Zero Runtime Overhead**: No reflection is used at runtime.
2. **Type Safety**: Errors are caught during compilation rather than at runtime.
3. **Reduced Boilerplate**: The processor writes hundreds of lines of ViewModel, Factory, and Navigation code that you would otherwise have to maintain.
4. **Agent Friendly**: The declarative nature of annotations makes it extremely easy for AI agents to understand your code's structure and generate new features accurately.

For more information, visit the [Main BuildKt MVI README](../README.md).
