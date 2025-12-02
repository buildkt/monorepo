# MVI Framework
This directory contains the core modules for buildkt's Model-View-Intent (MVI) framework. It is a powerful, 
opinionated, and highly-decoupled architecture for building modern, scalable, and testable Android applications with Jetpack Compose.

The framework is designed around a unidirectional data flow and a strict separation of concerns, 
automating the boilerplate of MVI implementation through annotation processing.

## Core Principles
*   **Unidirectional Data Flow:** State flows down from the `ViewModel` to the UI, and events (Intents)
    flow up from the UI to the `ViewModel`. This makes the app's behavior predictable and easy to debug.
*   **Single Source of Truth:** The `UiState` is the single, immutable source of truth for the UI at any given time.
*   **Separation of Concerns:**
    *   **UI (Panes):** Composable functions that are responsible only for displaying state and emitting user intents.
    *   **Reducer:** A pure function that evolves the current state based on an intent.
    *   **SideEffect:** A component that handles business logic with side effects (e.g., API calls, database access, navigation).
*   **Automation over Boilerplate:** A KSP annotation processor (`@NavigablePane`) generates the `ViewModel`, 
     navigation graph entries, and the necessary MVI plumbing, allowing developers to focus on feature logic.
*   **Decoupling:** The core logic is platform-agnostic. The UI (`Panes`) is decoupled from the `ViewModel` and the Design System.

## Modules
The framework is split into four distinct modules:

| Module                    | Description                                                                                                                   |
| ------------------------- |-------------------------------------------------------------------------------------------------------------------------------|
| `core:mvi:core`           | The platform-agnostic core of the MVI pattern. Defines the essential interfaces (`Reducer`, `SideEffect`, `Middleware`).      |
| `core:mvi:annotation`     | Contains the KSP annotations (`@NavigablePane`, `@WithSideEffect`) that drive the code generation.                            |
| `core:mvi:android`        | Android-specific implementations and helpers, including the base `ViewModel`, navigation extensions, and UI event collectors. |
| `core:mvi:annotation-processor` | The KSP processor that generates the MVI boilerplate code based on the annotations.                                           |

---
### 1. `core:mvi:core`
This module is written in pure Kotlin and has no Android dependencies. It defines the fundamental building blocks of the architecture.

#### Key Components:
*   **`Reducer<S, I>`:** An abstract class that defines a pure function `S.reduce(I): S`. Its sole responsibility is to take the current state and an intent and produce a new state.
*   **`SideEffect<S, I>`:** A functional interface that executes business logic. It can access the current state and the triggering intent. It returns a `SideEffectResult`.
*   **`SideEffects<S, I>`:** A collection interface that maps an `Intent` to its corresponding `SideEffect`.
*   **`SideEffectResult<I>`:** A sealed interface representing the possible outcomes of a `SideEffect`, such as `NewIntent`, `Navigation`, `ShowUiEvent`, or `NoOp`.
*   **`Middleware<S, I>`:** An interface for observing the MVI loop (intents, state changes, side effects) for logging, analytics, or debugging purposes.

---
### 2. `core:mvi:annotation`
This lightweight module contains only the annotations used to configure the code generation.

#### Annotations:
*   **`@NavigablePane(reducer: KClass<out Reducer<*, *>>)`:**
    *   **Target:** `@Composable` function.
    *   **Purpose:** Marks a Composable as a screen in the MVI architecture. The annotation processor uses this to generate a corresponding `ViewModel`, `ViewModel.Factory`, and a `NavGraphBuilder` extension function.
*   **`@WithSideEffect`:**
    *   **Target:** `sealed interface Intent`.
    *   **Purpose:** Marks an `Intent` as one that should be handled by a `SideEffect`. The processor uses this to generate the `SideEffects` builder DSL, allowing developers to easily provide an implementation in the navigation graph.

---
### 3. `core:mvi:android`
This module connects the platform-agnostic core to the Android framework.

#### Key Components:
*   **`ViewModel<S, I>`:** An abstract Android `ViewModel` that orchestrates the MVI loop. It manages the `UiState`, handles intents, executes side effects, and exposes flows for UI events and navigation events.
*   **`UiEvent`:** A sealed interface for one-shot UI events that are handled by the `Pane` (e.g., `ShowSnackbar`, `ShowToast`).
*   **`CollectUiEvents(...)`:** A `@Composable` helper function that collects the `uiEvents` flow from a `ViewModel` and displays the corresponding UI (e.g., a snackbar).
*   **`NavigationEvent`:** A sealed interface for one-shot navigation events (e.g., `PopBack`).
*   **`collectNavEventsAndNavigate(...)`:** An extension function on the `ViewModel` that collects navigation events and executes them on a `NavController`.
*   **Side Effect Helpers:** DSL functions like `navigationSideEffect` and `snackbarSideEffect` that simplify creating common side effects.

---
### 4. `core:mvi:annotation-processor`
This is the KSP (Kotlin Symbol Processing) implementation that automates the MVI setup.

#### How It Works:
When you annotate a composable like `CreateAddressPane` with `@NavigablePane(reducer = AddressReducer::class)`:

1.  **The Processor finds `@NavigablePane`:** It identifies the `CreateAddressPane` function and its associated `AddressReducer`.
2.  **It generates `CreateAddressViewModel.kt`:**
    *   A `ViewModel` class that inherits from `com.buildkt.mvi.android.ViewModel`.
    *   A `ViewModelProvider.Factory` for dependency injection.
3.  **It generates `CreateAddressPaneNavigation.kt`:**
    *   A `NavGraphBuilder.createAddressPane(...)` extension function.
    *   This function handles instantiating the `CreateAddressViewModel`.
    *   It defines a DSL `block` where you can provide `Middleware` and `SideEffect` implementations.
    *   It calls your original `CreateAddressPane` composable, passing in the `state`, `onIntent` function, and `uiEvents` flow from the `ViewModel`.

This process eliminates nearly all MVI boilerplate, allowing developers to simply define their `Pane`, `Intent`, `UiState`, and `Reducer`, and let the framework handle the rest.
