md
["Generate the MVI files for the 'Your Screen Name' screen shown in the attached screenshot."]

## Special Conditions
- [List any specific UI elements from the screenshot to EXCLUDE from the generated code.]

## Data Flow & State - General Guidelines
*   **Identify the Data Source:** Determine if the screen's primary data comes from a remote API, a local database, or is static.
*   **Small Lists vs. Large Lists:**
    *   For **small, non-paginated lists** (like a list of user addresses), model the data as a `List<YourItem>` directly within the `UiState` data class. This simplifies state updates.
    *   For **large, paginated lists** fetched from an API (like order history), use `androidx.paging`. The `UiState` should contain a `Flow<PagingData<YourItem>>`.
*   **Initial Data Loading:** The initial data fetch should be triggered by an `Intent` (e.g., `PaneLaunched`) fired from a `LaunchedEffect` block within the `Pane.kt` Composable. The `Reducer` will then delegate this task to a `SideEffect`.
*   **Screen Parameters:** If the screen requires parameters from the navigation route (e.g., a `restaurantId`), ensure it is passed as a parameter to the `Pane` function.

## Context
I am building a multi-module Android application using Jetpack Compose and a custom MVI (Model-View-Intent) architecture.
The architecture relies on several key file types per feature screen: Configuration, UiState, Intent, SideEffect, Reducer, and the Composable Pane.

I have two annotation processors:
1.  A processor that reads `@GenerateConfigurationDsl` on a `Configuration` data class to create a type-safe DSL builder for my navigation graph.
2.  A processor that reads `@NavigablePane(reducer = ...)` on a Composable `Pane` function. This processor uses the specified Reducer to automatically generate the ViewModel and the navigation graph boilerplate.

Your task is to act as an expert Android developer and generate all the necessary Kotlin files for the new screen based on the attached screenshot.

## Instructions for Generation:
1.  **Analyze the Screenshot:** Carefully examine the UI in the screenshot to identify all UI elements, states, user actions, and displayed data.
2.  **Generate `UiState.kt`:** Create an `@Immutable` data class that models the screen's state. For small lists, use `List<T>`.
3.  **Generate `Intent.kt`:** Create a sealed interface that defines every possible user interaction and asynchronous event result.
4.  **Generate `SideEffect.kt`:**
    *   **Crucially, define the side effects as a `data class` that holds `val` properties for each effect.** Do NOT use an interface.
    *   Each `val` should be a specific `SideEffect` type (e.g., `OneShotSideEffect`, `NavigationSideEffect`).
    *   For side effects that only navigate or have no operation, provide a default implementation directly in the data class constructor (e.g., `val onBackClicked: PopBackSideEffect<...> = PopBackSideEffect()`).
    *   Simulate API calls with a `kotlinx.coroutines.delay` and return mock data.
5.  **Generate `Configuration.kt`:**
    *   Create the configuration `data class` for the new screen, annotating it with `@GenerateConfigurationDsl`.
    *   It should contain a `route: String` and a `sideEffects: YourNewSideEffectsClass` property.
    *   **This data class MUST NOT inherit from any other class.**
6.  **Generate `Reducer.kt`:**
    *   Implement the reducer logic. The `reduce` function must be a pure function that only handles state changes.
    *   When updating an item in a list, use `.map()` to create a new list with the modified item.
    *   The `sideEffect` function should delegate to the `SideEffects` data class for I/O operations.
7.  **Generate `Pane.kt`:**
    *   Annotate it with `@NavigablePane(reducer = YourNewReducer::class)`.
    *   The function signature must accept `state: YourNewUiState` and `onIntent: (YourNewIntent) -> Unit`.
    *   **All UI components MUST come from the Fabrik design system (`FabrikButton`, `FabrikTopAppBar`). Do NOT use base Material 3 components like `Button` or `TopAppBar` directly.**
    *   Use icons from `androidx.compose.material.icons`.
    *   Apply theming using `FabrikTheme`.
    *   Connect UI events (e.g., `onClick`) to the appropriate `onIntent` calls.

## Final Output
Please provide the complete code for each of the six files, formatted correctly within separate Kotlin code blocks. Do not add any extra explanations outside of the code blocks.
