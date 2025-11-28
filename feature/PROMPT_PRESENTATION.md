md
["Generate the MVI files for the 'Your Screen Name' screen shown in the attached screenshot."]

## Special Conditions
- [List any specific UI elements from the screenshot to EXCLUDE from the generated code.]

## Data Flow & State - General Guidelines
- Identify the Data Source: Determine if the screen's primary data comes from a remote API, a local database, or is static.
- Small Lists vs. Large Lists:
  - For small, non-paginated lists, model the data as a List<YourItem> directly within the UiState data class.
  - For large, paginated lists, use androidx.paging. The UiState should contain a Flow<PagingData<YourItem>>.
- Initial Data Loading: The initial data fetch should be triggered by an Intent (e.g., LoadData) annotated with @WithSideEffect. 
  This intent is fired from a LaunchedEffect block within the Pane Composable. The Reducer will delegate this task 
  to the generated SideEffects class.
- Screen Parameters: If the screen requires parameters from the navigation route (e.g., a restaurantId),
  ensure it is passed as a parameter to the Pane function.
- Use 'feature/address' as example.

## Context
I am building a multi-module Android application using Jetpack Compose and a custom MVI (Model-View-Intent) architecture.
The architecture relies on several key file types per feature screen: UiState, Intent, SideEffects, Reducer, and the Composable Pane.
The annotation processor handles the rest.

My annotation processor uses two key annotations:
1. @WithSideEffect: Placed on an Intent class, this annotation triggers the automatic generation of a SideEffects class 
   and its corresponding ViewModel boilerplate. The processor creates a handler function in SideEffects for each annotated intent.
2. @NavigableComposable(reducer = ...): Placed on a Composable Pane function, this annotation links the UI to its Reducer, 
   enabling the processor to generate the navigation graph connections and ViewModel wiring. The composable function have the following
   parameters:  state: UiState, onIntent: (Intent) -> Unit, uiEvents: Flow<UiEvent>, modifier: Modifier = Modifier,  plus any navigation arguments.

Your task is to act as an expert Android developer and generate the core MVI files for a new screen.

## Instructions for Generation:
1. **Analyze the Requirements:** Carefully examine the screen's requirements to identify all UI elements, states, user actions, and data.
2. **Generate `UiState.kt`:** Create an `@Immutable` data class that models the screen's state. For small lists, use `List<T>`.
3. **Generate `Intent.kt`:** 
       - Create a sealed interface that defines every possible user interaction and asynchronous event result.
       - Crucially, annotate every Intent class that should trigger an asynchronous operation (like an API call or navigation) 
       with @WithSideEffect.
4. **Create a class that extends `Reducer<S, I>`:**
    *   Implement the reduce function using the extension signature: override fun S.reduce(intent: I): S.
    *   This function must be a pure function that only handles state changes.
    *   When updating an item in a list, use .map() to create a new, immutable list.
5. **Generate `Pane.kt`:**
    *   Annotate the main composable function with @NavigableComposable(reducer = YourNewReducer::class).
    *   All high-level UI components MUST come from the provided design system (ScreenScaffold, Button, TextField). Do NOT use base Material 3 components directly.
    *   Use icons from `androidx.compose.material.icons`.
    *   Apply theming using `ExtendedMaterialTheme` (also the extension property `Spacers`.
    *   Connect UI events (e.g., `onClick`) to the appropriate `onIntent` calls.
    *   The generated `Pane` should contain the following API as mandatory (plus the navigation parameters if it has)
   
```kotlin
@NavigableComposable(reducer = YourReducer::class)
@Composable
fun YourPane(
    state: YourUiState,
    onIntent: (YourIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    CollectUiEvents(uiEvents, snackbarHostState)
    // ...
}
```

## Final Output
Please provide the complete code for each of the six files, formatted correctly within separate Kotlin code blocks. 
Do not add any extra explanations outside of the code blocks.
