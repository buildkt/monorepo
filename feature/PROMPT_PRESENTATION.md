md
[Your Goal - e.g., "Generate the MVI files for the 'Checkout' screen shown in the attached screenshot."]

## Special Conditions
- [List any specific UI elements from the screenshot to EXCLUDE from the generated code.]
- [Example: Do not add the map view.]
- [Example: Do not add the 'Delivery by store staff' section.]

## Data Flow & State - General Guidelines
*   **Identify the Data Source:** Determine if the screen's primary data comes from a remote API, a local database, or is static.
*   **Simple State:** If the screen's state can be fully represented by simple properties
    (e.g., text fields, loading booleans, a small static list), model it directly in the `UiState` data class.
*   **Complex/Large Lists:** If the screen displays a long, scrollable list of items fetched from an API
    (e.g., restaurant menus, order history), use the `androidx.paging` library for efficient data loading. 
    In this case, the `UiState` should contain a `Flow<PagingData<YourItem>>`.
*   **Initial Data Loading:** The initial data fetch should be triggered by an `Intent` (e.g., `LoadScreenData`) 
    fired from a `LaunchedEffect` block within the `Pane.kt` Composable. The `Reducer` will then delegate this task to a `SideEffect`.
*   **Screen Parameters:** If the screen requires parameters from the navigation route (e.g., a `restaurantId`), 
    ensure it is passed as a parameter to the `Pane` function.

## Context
I am building a multi-module Android application using Jetpack Compose and a custom MVI (Model-View-Intent) architecture. 
The architecture relies on several key file types per feature screen: Configuration, UiState, Intent, SideEffect, Reducer, and the Composable Pane.

I have two annotation processors:
1.  A processor that reads `@GenerateConfigurationDsl` on a `Configuration` data class to create a type-safe DSL builder for my navigation graph.
2.  A processor that reads `@NavigablePane(reducer = ...)` on a Composable `Pane` function. 
This processor uses the specified Reducer to automatically generate the ViewModel and the navigation graph boilerplate (e.g., `NavGraphBuilder.profilePane(...)`).

Your task is to act as an expert Android developer and generate all the necessary Kotlin files for the new screen based on the attached screenshot.

## Instructions for Generation:
1.  **Analyze the Screenshot:** Carefully examine the UI in the screenshot to identify:
   *   All UI elements (Text, Buttons, Icons, etc.).
   *   The different states the UI can be in (e.g., loading, content, error).
   *   The actions a user can perform (e.g., clicking a button, navigating back).
   *   The data displayed on the screen.
2.  **Generate `UiState.kt`:** Create a data class that models the entire state of the screen. Include properties for text field values, loading indicators, and the data required by the UI.
3.  **Generate `Intent.kt`:** Create a sealed interface that defines every possible user interaction and asynchronous event result (e.g., `BackButtonClicked`, `ScreenDataLoaded(val data: ...)`).
4.  **Generate `SideEffect.kt`:** Define the necessary side-effect functions for asynchronous operations like API calls. For now, you can simulate API calls with a `kotlinx.coroutines.delay` and return mock data that matches the `UiState`.
5.  **Generate `Configuration.kt`:** Create the configuration data class for the new screen, annotating it with `@GenerateConfigurationDsl`. It should contain a `route` and a `sideEffects` property for handling navigation events.
6.  **Generate `Reducer.kt`:** Implement the reducer logic. The `reduce` function should handle state changes and delegate to `SideEffect` functions for I/O operations.
7.  **Generate `Pane.kt`:** This is the most critical file. Create the Composable function for the screen.
   *   Annotate it with `@NavigablePane(reducer = YourNewReducer::class)`.
   *   The function signature must accept `state: YourNewUiState` and `onIntent: (YourNewIntent) -> Unit`.
   *   Build the UI using Jetpack Compose components.
   *   **Crucially, use components from our design system where appropriate:** `FabrikTopAppBar`, `FabrikButton`, etc.
   *   **Use icons from the official Material 3 libraries:** `androidx.compose.material.icons`.
   *   **Apply theming using `FabrikTheme`:** e.g., `FabrikTheme.colorScheme.primary`, `FabrikTheme.typography.bodyLarge`.
   *   Connect UI events (e.g., `onClick`) to the appropriate `onIntent` calls.

## Final Output
Please provide the complete code for each of the six files, formatted correctly within separate Kotlin code blocks. Do not add any extra explanations outside of the code blocks.
