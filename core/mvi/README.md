# MVI Framework
This directory contains the core modules for buildkt's Model-View-Intent (MVI) framework.
It is a powerful, opinionated, and highly-decoupled architecture for building modern, scalable, and testable applications with Jetpack Compose.

The framework is designed around a unidirectional data flow and a strict separation of concerns, automating the boilerplate of MVI implementation through annotation processing.

## Core Principles
- Unidirectional Data Flow: State flows down from the ViewModel to the UI, and events (Intents) flow up from the UI to the ViewModel.
  This makes the app's behavior predictable and easy to debug.
- Single Source of Truth: The UiState is the single, immutable source of truth for the UI at any given time.
- Separation of Concerns:
    - UI (Panes): Composable functions responsible only for displaying state and emitting user intents.
    - Reducer: A pure function that evolves the current state based on an intent, with no side effects.
    - SideEffect: A component that handles all asynchronous work (e.g., API calls, database access, navigation).
- Automation over Boilerplate: A KSP annotation processor (@MviScreen) generates the ViewModel, navigation graph entries, and the necessary MVI plumbing,
  allowing developers to focus on feature logic.
- Decoupling: The core logic is platform-agnostic. The UI (Panes) is decoupled from the ViewModel and the Design System.

## Modules
The framework is split into four distinct modules:
| Module                        | Description                                                                                                                     |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| `core:mvi:core`                 | The platform-agnostic core of the MVI pattern. Defines the essential components (`Reducer`, `SideEffect`, `Middleware`).      |
| `core:mvi:annotation`           | Contains the KSP annotations (`@MviScreen`, `@TriggersSideEffect`, `@NavArgument`) that drive code generation.                |
| `core:mvi:android`              | Android-specific implementations and helpers, including the base `ViewModel`, navigation extensions, and UI event collectors. |
| `core:mvi:annotation-processor` | The KSP processor that generates the MVI boilerplate code based on the annotations.                                           |

---
### 1. `mvi:core`
This module is written in pure Kotlin and has no Android dependencies, making it suitable for multiplatform use.
It defines the fundamental building blocks of the architecture.

Key Components:
- **`Reducer<S, I>`**: A functional interface that defines a pure function `reduce(S, I): S`. Its sole responsibility is to take the current state and an intent and produce a new state.
- **`SideEffect<S, I>`**: A functional interface that executes business logic. It can access the current state and the triggering intent and returns a `SideEffectResult`.
- **`SideEffectMap<S, I>`**: A functional interface that maps an `Intent` to its corresponding `SideEffect`.
- **`SideEffectResult<I>`**: A sealed class representing the possible outcomes of a `SideEffect`, such as `NewIntent`, `Navigation`, `ShowUiEvent`, or `NoOp`.
- **`Middleware<S, I>`**: An abstract class for observing the MVI loop (intents, state changes, side effects) for logging, analytics, or debugging purposes.

---
### 2. `mvi:annotation`
This lightweight module contains only the annotations used to configure code generation.

Annotations:
- **`@MviScreen(uiState: KClass<*>, intent: KClass<*>)`**:
    - **Target**: `@Composable` function.
    - **Purpose**: Marks a Composable as a screen in the MVI architecture. The annotation processor uses this to generate a corresponding `ViewModel`, `ViewModel.Factory`, and a `NavGraphBuilder` extension function.
- **`@TriggersSideEffect`**:
    - **Target**: `class` (specifically, a sub-class of your sealed `Intent` interface).
    - **Purpose**: Marks an `Intent` as one that should be handled by a `SideEffect`. The processor uses this to generate the `SideEffectBuilder` DSL, allowing developers to easily provide an implementation in the navigation graph.
- **`@NavArgument`**:
    - **Target**: `@Parameter` on a Composable function.
    - **Purpose**: Marks a parameter as a navigation argument that should be extracted from the `NavBackStackEntry`.

---
### 3. `mvi:android`
This module connects the platform-agnostic core to the Android framework.

Key Components:
- `ViewModel<S, I>`: An abstract Android ViewModel that orchestrates the MVI loop. It manages the `UiState`, handles intents, executes side effects, and exposes `SharedFlow`s for UI events and navigation events.
- `UiEvent`: A sealed interface for one-shot UI events that are handled by the Pane (e.g., `ShowSnackbar`, `ShowToast`).
- `CollectUiEvents(...)`: A `@Composable` helper function that collects the `uiEvents` flow from a `ViewModel` and displays the corresponding UI.
- `NavigationEvent`: A sealed interface for one-shot navigation events (e.g., `To`, `PopBack`).
- `CollectNavigationEvents(...)`: A `@Composable` helper function that collects navigation events and executes them on a `NavController`.
- `Side Effect Helpers`: DSL functions like `routeTo`, `navigate`, `showSnackbar`, and `showToast` that simplify creating common side effects.

---
### 4. `mvi:annotation-processor`
This is the KSP (Kotlin Symbol Processing) implementation that automates the MVI setup.

How It Works:
When you annotate a composable like `CreateAddressPane` with `@MviScreen`:
1. The Processor finds `@MviScreen`: It identifies the `CreateAddressPane` function and its associated `UiState` and `Intent` types.
2. It generates `CreateAddressViewModel.kt`:
    - A `CreateAddressViewModel` class that inherits from `com.buildkt.mvi.android.ViewModel`.
    - A `CreateAddressViewModelFactory` for dependency injection.
3. It generates `CreateAddressPaneNavigation.kt`:
    - A `NavGraphBuilder.createAddressPane(...)` extension function.
    - This function handles instantiating the `CreateAddressViewModel`.
    - It defines a DSL `config` block where you must provide a `reducer` and can optionally provide `middlewares` and `sideEffects` implementations.
    - It scans for `@NavArgument` parameters and generates the code to extract them from the `NavBackStackEntry`.
    - It calls your original `CreateAddressPane` composable, passing in the `state`, `onIntent` function, `uiEvents` flow, and any defined navigation arguments.

This process eliminates nearly all MVI boilerplate, allowing developers to simply define their `Pane`, `Intent`, `UiState`, `Reducer`, and `SideEffect` logic, and let the framework handle the rest.
