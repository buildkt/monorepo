# BuildKt MVI Annotation Processor ⚙️

The engine behind the automation. This module is a **Kotlin Symbol Processing (KSP)** plugin that eliminates the hundreds of lines of boilerplate required to implement the MVI pattern manually.

## 🛠 What it Generates

For every `@MviScreen` annotated Composable, the processor generates a complete suite of support classes:

### 1. `*ViewModel` & `*Factory`
Generates a specialized Android `ViewModel` that hosts the MVI loop. It also generates a `ViewModelProvider.Factory` so that the ViewModel can be instantiated with the necessary logic (Reducer, SideEffects) without manual plumbing.

### 2. `NavGraphBuilder.*Pane()`
Generates a type-safe extension function for the Jetpack Navigation Component. This is where you configure your screen's behavior:
```kotlin
navController.composable(...) {
    profilePane(navController, route = "profile") {
        reducer = ProfileReducer()
        sideEffects {
            loadUser = sideEffect { ... }
        }
    }
}
```

### 3. `*SideEffectMap`
Generates an interface and a DSL implementation that maps your `Intent` sealed classes to their corresponding `SideEffect` logic. It automatically handles the `when(intent)` routing for you.

### 4. Hilt Modules
If you use decoupled side effects with `@MviSideEffects`, the processor generates a Dagger/Hilt `Module` and an `EntryPoint` to automatically bind and inject your business logic into the generated `ViewModel`.

---

## 🧭 How it Works

1. **Scanning**: The processor finds all functions annotated with `@MviScreen`.
2. **Validation**: It ensures the Composable has the required `state` and `onIntent` parameters with matching types.
3. **Intent Analysis**: It inspects the `Intent` sealed hierarchy to build a exhaustive mapping of possible actions.
4. **Code Generation**: Using **KotlinPoet**, it writes the `ViewModel`, `Navigation`, and `SideEffect` infrastructure files.
5. **Argument Binding**: It looks for `@NavArgument` and generates the code to extract those values from the `NavBackStackEntry`.

---

## 📦 Installation

Add the KSP plugin and the processor to your module's `build.gradle.kts`:

```kotlin
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    // The processor itself
    ksp("com.buildkt.mvi:annotation-processor:<version>")

    // The annotations it looks for
    implementation("com.buildkt.mvi:annotation:<version>")
}
```

## ⚠️ Requirements
- **Kotlin 2.0+**: Leverages modern KSP capabilities.
- **Sealed Intents**: Your `Intent` type must be a `sealed interface` or `sealed class` for the DSL generation to work.
- **Compose**: Designed specifically for Jetpack Compose `Pane` functions.

For more information, visit the [Main BuildKt MVI README](../README.md).
