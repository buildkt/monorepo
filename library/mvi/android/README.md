# BuildKt MVI Android 🤖

This module provides the Android-specific engine and UI helpers for the BuildKt MVI framework. It bridges the platform-agnostic core with the Android Lifecycle, Navigation, and Compose.

## 🚀 Key Features

### 🏗️ Lifecycle-Aware ViewModel
The `ViewModel<S, I>` class integrates the MVI loop directly into the `androidx.lifecycle.ViewModel`. It manages state persistence across configuration changes and automatically handles the lifecycle of asynchronous side effects.

### 🧭 Uncoupled Navigation
Navigation logic is completely removed from your UI. Your business logic emits `NavigationEvent`s, which are handled by the framework:
- **`CollectNavigationEvents`**: A Composable helper that routes events to your `NavController`.
- **`PopBackWithResult`**: Built-in support for returning data between screens via `SavedStateHandle`.

### 🔍 Time-Travel Debugger Overlay
A powerful, draggable floating UI that lets you:
- Scrub through the entire history of your screen's state.
- See real-time diffs between state transitions.
- Replay intents to reproduce bugs instantly.

Enable it in your `NavHost` DSL:
```kotlin
profilePane(...) {
    timeTravel {
        enable = true
        maxHistorySize = 50
    }
}
```

### 📝 Integrated Logging
The `LogMiddleware` provides a visual trace of your MVI loop in Logcat:
```text
D/MVI: ┌ INTENT
D/MVI: ├─ LoginAction(user="matias")
D/MVI: └
D/MVI: ┌ STATE
D/MVI: ├─ ProfileUiState(isLoading=true)
D/MVI: └ (Caused by LoginAction)
```

## 📦 Installation

```kotlin
dependencies {
    implementation("com.buildkt.mvi:android:<version>")
}
```

## 🛠 Advanced: Navigation Results
Receiving data from a previous screen is trivial with `CollectSavedStateResults`:

```kotlin
@MviScreen(...)
@Composable
fun MainPane(viewModel: MainViewModel) {
    CollectSavedStateResults<String>(viewModel.savedStateHandle) { selectedId ->
        viewModel.onIntent(MainIntent.OnItemSelected(selectedId))
    }
}
```

For more information, visit the [Main BuildKt MVI README](../README.md).
