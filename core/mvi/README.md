# MVI Core Module (`:core:mvi`)
This module contains the platform-agnostic core components of the Fabrik MVI (Model-View-Intent) architecture. 
It provides the fundamental building blocks for state management, ensuring a predictable, unidirectional data flow.

The primary goal of this module is to enforce a strict separation of concerns between pure state-logic 
and asynchronous operations (side effects).

## Core Components
### 1. `Reducer<S, I>`
The `Reducer` is the brain of the architecture. It is an abstract class responsible for processing 
intents and evolving the screen's state. Its work is split into two distinct, crucial functions:

#### `reduce(intent: I): S`
-   **Purpose:** A **pure function** that calculates the new screen state based on the current state and an incoming intent.
-   **Implementation:** It's an extension function on the state `S` (`fun S.reduce(intent: I): S`), which allows for concise and readable state update logic.
-   **Rule:** This function **must not** perform any I/O, network requests, or any other asynchronous work. Its only job is to produce a new state.

#### `sideEffect(state: S, intent: I): SideEffect<S, I>?`
-   **Purpose:** Determines if an incoming intent should trigger any asynchronous work.
-   **Implementation:** It returns a `SideEffect` instance if an operation (like an API call or database query) is needed, or `null` if the intent only causes a state change.
-   **Rule:** This function **does not execute** the work; it only declares it. The execution is handled by the `ViewModel`.

### 2. `SideEffect<S, I>`
A `SideEffect` represents a unit of work that happens outside the `Reducer`'s pure state-update cycle. This is where all asynchronous operations live.
-   **Type:** A functional interface `fun interface SideEffect`.
-   **Execution:** It's a `suspend` function that takes the current `state` and the triggering `intent` as context.
-   **Result:** It returns a `SideEffectResult`, which tells the `ViewModel` what to do next.

### 3. `SideEffectResult<I>`
This sealed interface represents the outcome of a `SideEffect` execution.

-   `NoOp`: The side effect completed without producing any further action.
-   `NewIntent(intent: I)`: The side effect produced a single new intent (e.g., `UsersLoaded(users)`), which is then fed back into the `Reducer`.
-   `NewIntents(intents: Flow<I>)`: The side effect produced a stream of new intents over time (e.g., from a database subscription).
-   `Navigation(event: Any)`: The side effect triggered a navigation event. The generic `event` is interpreted by the platform-specific `mvi-android` module.

### Helper Functions
This module also provides convenient builders for creating common `SideEffect` types:

-   `intentSideEffect { ... }`: For simple, one-shot async operations that return a single new intent.
-   `observableSideEffect { ... }`: For subscribing to a `Flow` that emits intents over time.
-   `parallelSideEffect(...)`: For executing multiple side effects concurrently and merging their results.
-   `noOpSideEffect()`: A default side effect that does nothing.

## Unidirectional Data Flow
The components in this module work together to create a strict, easy-to-follow data flow:

1.  **Intent:** The UI dispatches an `Intent` (e.g., `SaveButtonClicked`).
2.  **Reducer (`reduce`):** The `Reducer` immediately processes the intent to produce a new `State` (e.g., setting `isLoading = true`). The UI instantly reflects this new state.
3.  **Reducer (`sideEffect`):** The `Reducer` also determines that the `SaveButtonClicked` intent should trigger an API call and returns a `SaveUserData` `SideEffect`.
4.  **ViewModel (Execution):** The `ViewModel` (from the `mvi-android` module) executes the `SideEffect`.
5.  **SideEffect Result:** The `SideEffect` completes and returns a `SideEffectResult`, such as `NewIntent(UserSaveSuccess)`.
6.  **Loop:** The `UserSaveSuccess` intent is fed back into the `Reducer`, which updates the state accordingly (e.g., `isLoading = false`, `showSuccessMessage = true`), completing the cycle.

This predictable flow makes the application easier to debug, test, and reason about.
