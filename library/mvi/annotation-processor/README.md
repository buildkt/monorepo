# BuildKt MVI Annotation Processor

The heart of the BuildKt MVI framework's automation. This is a **Kotlin Symbol Processing (KSP)** plugin that eliminates the boilerplate usually associated with MVI.

## What it Generates

For every `@MviScreen` annotated composable, the processor generates:

1.  **`*ViewModel`**: A full-featured `ViewModel` configured with your Reducer and SideEffects.
2.  **`*ViewModelFactory`**: A Dagger/Hilt compatible factory for providing the ViewModel to the UI.
3.  **`NavGraphBuilder.*Pane()`**: An extension function for Jetpack Navigation that provides a type-safe DSL for configuring your screen's logic.
4.  **`*SideEffectMap`**: An internal bridge that routes intents to their corresponding side effect implementations.

## Installation

```kotlin
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    ksp("com.buildkt.mvi:annotation-processor:<version>")
}
```

---
For full documentation and usage instructions, see the [Main README](../README.md).
