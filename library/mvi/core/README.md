# BuildKt MVI Core

This is the platform-agnostic core of the BuildKt MVI framework. It contains the base interfaces and logic that are common to all platforms.

## Key Components

- **`Reducer<S, I>`**: A functional interface for pure state transitions.
- **`SideEffect<S, I, N>`**: A functional interface for asynchronous operations; `N` is the navigation event type
  (`Nothing` for side effects that never navigate).
- **`Middleware<S, I>`**: A mechanism to intercept the MVI loop for logging, analytics, or debugging.
- **`StateHolder<S, I, N>`**: The internal engine that manages the Unidirectional Data Flow (UDF).

## Multiplatform Ready
`mvi-core` is written in pure Kotlin and has no dependencies on Android. This makes it the foundation for future Kotlin Multiplatform (KMP) support.

---
For full documentation and usage instructions, see the [Main README](../README.md).
