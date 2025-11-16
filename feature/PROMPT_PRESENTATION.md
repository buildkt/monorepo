[Your Goal - "Generate the MVI files for the 'Restaurants detail' screen shown in the attached screenshot."]

## Special Conditions
- The group order is not needed.
- UBer One button is not needed
- the overflow button in the top bar is still no needed
- the tabs on the top bar is also no needed.

## Data Flow & State
- The screen's state is simple and can be fully contained within the `UiState` data class (e.g., text fields, loading booleans).
- The primary data is a paginated list of `Menues` objects.
- Use the `androidx.paging` library.
- The `UiState` should contain `val items: Flow<PagingData<MenuListItem>>`.
- The data loading should be triggered by a `LoadRestaurantInfo` intent fired from a `LaunchedEffect` in the `Pane`.
- The `Reducer` should handle `LoadRestaurantInfo` by creating a `Pager` and assigning its `flow` to the `UiState`.
- The Restaurant information should be triggered by a `LoadRestaurantInfo` intent fired from a `LaunchedEffect` in the `Pane`.
- The resturant id should be received as a paramter from the navigation (it is part of it route)

## Context: 
I am building a multi-module Android application using Jetpack Compose and a custom MVI (Model-View-Intent) 
architecture. The architecture relies on several key file types per feature screen: Configuration, 
UiState, Intent, SideEffect, Reducer, and the Composable Pane.

I have two annotation processors:
1. A processor that reads @GenerateConfigurationDsl on a Configuration data class to create a type-safe 
DSL builder for my navigation graph.
2. A processor that reads @NavigablePane(reducer = ...) on a Composable Pane function. This processor 
uses the specified Reducer to automatically generate the ViewModel and the navigation graph boilerplate 
(e.g., NavGraphBuilder.profilePane(...)).

Your task is to act as an expert Android developer and generate all the necessary Kotlin files for 
the new screen based on the attached screenshot and the provided example files from the existing "Address" feature.

## Example Files from the "Address" feature
- Configuration.kt: Defines the navigation route and the side-effects contract for the screen.
- UiState.kt: A data class representing all the state needed to render the UI.
- Intent.kt: A sealed interface defining all user actions and events that can happen on the screen.
- SideEffect.kt: Contains implementations for asynchronous operations like validation or API calls.
- Reducer.kt: A pure function that takes the current state and an intent, and produces a new state. 
It also defines which side-effect to trigger for a given intent.
- Pane.kt: The @Composable function that renders the UI based on the UiState and emits Intents based on user interaction. 
It is annotated with @NavigablePane.

## Instructions for Generation:
1. Analyze the Screenshot: Carefully examine the UI in the screenshot to identify:
   - All UI elements (Text fields, buttons, labels, etc.).
   - The different states the UI can be in (e.g., loading, error, success, initial).
   - The actions a user can perform (e.g., typing in a field, clicking a button).
   - The data displayed on the screen.
2. Generate UiState.kt: Create a data class that models the entire state of the screen. 
Include properties for text field values, error messages, loading indicators, and any other dynamic UI elements.
3. Generate Intent.kt: Create a sealed interface that defines every possible user interaction and aysnchronous event result. 
Examples: FirstNameChanged(val value: String), SaveChangesClicked, ProfileUpdateSuccess, ProfileUpdateFailed(val error: String).
4. Generate SideEffect.kt: Define the necessary side-effects. For this screen, this might include
validateFirstName, validateLastName, and saveProfileData. For now, you can implement simple validation 
logic (e.g., check for blank strings) and assume the save action will be implemented later (use a NoOpSideEffect placeholder if needed).
5. Generate Configuration.kt: Create the configuration data class for the new screen, annotating it with 
@GenerateConfigurationDsl. It should contain a route and a sideEffects property that references a new SideEffects
data class containing all the side-effects you defined.
6. Generate Reducer.kt: Implement the reducer logic. It should have two when blocks:
   - reduce: Handles state changes for each intent.
   - sideEffect: Maps intents to their corresponding side-effect functions.
7. Generate Pane.kt: This is the most critical file. Create the Composable function for the screen.
   - Annotate it with @NavigablePane(reducer = YourNewReducer::class).
   - The function signature must accept state: YourNewUiState and onIntent: (YourNewIntent) -> Unit.
   - Build the UI using Jetpack Compose, faithfully recreating the layout from the screenshot. Use components 
   from my design system like DecoratedTextField, TextFieldLabel, DynamicTopAppBar, etc., as seen in the AddressPane.kt example.
   - Connect UI events (e.g., onValueChange, onClick) to the appropriate onIntent calls.
    
## Final Output
Please provide the complete code for each of the six files, formatted correctly within separate Kotlin 
code blocks. Do not add any extra explanations outside of the code blocks.