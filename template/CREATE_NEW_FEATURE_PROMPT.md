# Generate New Feature from Template

Generate a new feature module structure based on the template folder and a feature specification template. The template follows a clean architecture pattern with three modules: **domain**, **data**, and **presentation**.

## Context

You are tasked with creating a new feature by copying and adapting the template structure. When provided with a `FEATURE_GENERATION_TEMPLATE.md` file (or similar) containing feature specifications, screenshots, and screen requirements, you must:

1. Extract feature requirements from the template file
2. Generate the complete multi-module structure
3. Create all screens specified in the template
4. Generate navigation flow connecting all screens
5. Implement domain models and repository interfaces
6. Implement data layer with fake/simulated API

The template contains:
- `template/domain/` - Domain layer with models, repository interfaces, and use cases
- `template/data/` - Data layer with repository implementations and data sources
- `template/feature-a/` - Presentation layer with MVI architecture (UI components, ViewModels, etc.)

## Processing the Feature Generation Template

When you receive a `FEATURE_GENERATION_TEMPLATE.md` file:

1. **Extract Feature Information:**
   - Feature name: `{featureName}` (e.g., `issue`, `issue-creation`)
   - Feature description
   - Number of screens and their names

2. **Generate Domain Layer:**
   - Create domain models as specified in the "Domain Models" section
   - Create repository interface as specified in the "Repository Interface" section

3. **Generate Data Layer:**
   - Implement repository interface
   - Create fake/simulated data sources with delays (1-2 seconds)
   - Implement caching strategy as specified

4. **Generate Presentation Layer:**
   - For each screen in the "Screens & Flow" section:
     - Generate UiState.kt based on screen requirements
     - Generate Intent.kt with all user interactions
     - Generate Reducer.kt for state management
     - Generate Pane.kt (Composable UI) following MVI patterns
     - Generate SideEffects.kt for async operations
   - Create Navigation.kt connecting all screens

5. **Apply All Replacements:**
   - Update namespaces, packages, class names
   - Update project references
   - Add modules to settings.gradle.kts

## Template Structure Reference

```
template/
├── domain/
│   ├── build.gradle.kts
│   ├── consumer-rules.pro
│   └── src/main/kotlin/com/buildkt/feature/domain/
│       ├── Domain.kt
│       ├── repository/
│       │   └── Repository.kt
│       └── usecase/
│           └── UseCase.kt
├── data/
│   ├── build.gradle.kts
│   ├── consumer-rules.pro
│   └── src/main/kotlin/com/buildkt/feature/data/
│       ├── RepositoryImpl.kt
│       ├── cache/
│       │   └── LocalDataSource.kt
│       └── remote/
│           └── RemoteDataSource.kt
└── feature-a/
    ├── build.gradle.kts
    ├── consumer-rules.pro
    └── src/main/kotlin/com/buildkt/feature/featureName/presentation/
        ├── CreateFeaturePane.kt
        ├── CreateFeatureUiState.kt
        ├── CreateFeatureReducer.kt
        ├── FeatureNameIntent.kt
        └── SideEffects.kt
```

## Target Structure for Multi-Screen Features

For a feature named `{featureName}` with multiple screens:

```
samples/
└── {featureName}/
    ├── domain/
    │   ├── build.gradle.kts
    │   ├── consumer-rules.pro
    │   └── src/main/kotlin/com/buildkt/feature/{featureName}/domain/
    │       ├── {ModelName}.kt (models as specified)
    │       └── repository/
    │           └── {FeatureName}Repository.kt
    ├── data/
    │   ├── build.gradle.kts
    │   ├── consumer-rules.pro
    │   └── src/main/kotlin/com/buildkt/feature/{featureName}/data/
    │       ├── {FeatureName}RepositoryImpl.kt
    │       ├── cache/
    │       │   └── LocalDataSource.kt
    │       └── remote/
    │           └── RemoteDataSource.kt
    └── (presentation module)
        ├── build.gradle.kts
        ├── consumer-rules.pro
        └── src/main/kotlin/com/buildkt/feature/{featureName}/
            ├── {FeatureName}Navigation.kt (navigation flow)
            └── presentation/
                ├── {screen1}/ (subpackage per screen)
                │   ├── {Screen1Name}Pane.kt
                │   ├── {Screen1Name}UiState.kt
                │   ├── {Screen1Name}Reducer.kt
                │   ├── {Screen1Name}Intent.kt
                │   └── SideEffects.kt
                └── {screen2}/
                    ├── {Screen2Name}Pane.kt
                    ├── {Screen2Name}UiState.kt
                    ├── {Screen2Name}Reducer.kt
                    ├── {Screen2Name}Intent.kt
                    └── SideEffects.kt
```

## Screen Generation Guidelines

For each screen defined in the feature template:

### 1. UiState.kt
- `@Immutable data class` with all state properties
- Loading states, error states, form field values (when the screen has forms)
- For lists: `List<T>` for small lists, `Flow<PagingData<T>>` for paginated
- Validation error states for form fields (when applicable)
- Display-only or settings screens may have minimal state (e.g. loaded config, selected language)

### 2. Intent.kt
- Sealed interface with all user interactions
- Form field changes, button clicks, navigation actions (e.g. `BackClicked`, `AnalyticsTabClicked`, `SettingsTabClicked`)
- Annotate async operations and navigation triggers with `@TriggersSideEffect`
- Result intents (Success/Failure) for async operations; optional state-loaded intents (e.g. `SetupProgressLoaded`) for sync or async load results

### 3. Reducer.kt
- Function: `fun {screenName}Reducer(): Reducer<{ScreenName}UiState, {ScreenName}Intent>`
- Pure functions for state mutations
- Use `.map()` for immutable list updates

### 4. Pane.kt
- Annotate with `@MviScreen` (or `@NavigableComposable`)
- Signature: `state: UiState, onIntent: (Intent) -> Unit, uiEvents: Flow<UiEvent>, modifier: Modifier = Modifier`
- Add `@NavArgument` parameters for navigation params
- Use design system components (ScreenScaffold, Button, TextField, ListItem, etc.)
- `LaunchedEffect` for initial data loading
- `CollectUiEvents` for snackbar/error handling

### 5. SideEffects.kt
- Side effect functions for each `@TriggersSideEffect` intent
- Handle async operations (API calls, validation, navigation)
- Use repository for data operations
- Return Success/Failure intents for async work; return state-update intents only when no navigation is needed (e.g. `SetupProgressLoaded` for a settings screen)

## Navigation Flow Generation

Create `{FeatureName}Navigation.kt`:

```kotlin
fun NavGraphBuilder.{featureName}FlowNavigation(
    navController: NavController,
    route: String,
    repository: {FeatureName}Repository = {FeatureName}RepositoryImpl(),
) = navigation(
    route = route,
    startDestination = {SCREEN1}_ROUTE,
) {
    {screen1}Pane(navController, route = {SCREEN1}_ROUTE) {
        reducer = {screen1}Reducer()
        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)
            someAction = routeTo { _, _ -> {SCREEN2}_ROUTE }
        }
    }

    {screen2}Pane(navController, route = {SCREEN2}_ROUTE) {
        reducer = {screen2}Reducer()
        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)
        }
    }
}
```

**Tab or peer navigation:** When screens are peers (e.g. bottom nav: HABITS, ANALYTICS, SETTINGS), each screen is a route and tab taps trigger navigation. Add intents like `AnalyticsTabClicked`, `SettingsTabClicked` and wire them in side effects: `analyticsTabClicked = routeTo { _, _ -> ANALYTICS_ROUTE }`. Each pane’s bottom nav should send the corresponding intent when a different tab is tapped.

## Replacement Rules

### Namespace Replacements
- `com.buildkt.feature.domain` → `com.buildkt.feature.{featureName}.domain`
- `com.buildkt.feature.data` → `com.buildkt.feature.{featureName}.data`
- `com.buildkt.feature.featureName` → `com.buildkt.feature.{featureName}`

### Package Name Replacements
- `package com.buildkt.feature.domain` → `package com.buildkt.feature.{featureName}.domain`
- `package com.buildkt.feature.data` → `package com.buildkt.feature.{featureName}.data`
- `package com.buildkt.feature.featureName.presentation` → `package com.buildkt.feature.{featureName}.presentation.{screenName}`
- Update all imports accordingly

### Project Reference Replacements
- `projects.template.domain` → `projects.samples.{featureName}.domain`
- `projects.template.data` → `projects.samples.{featureName}.data`

### Settings.gradle.kts
Add:
```kotlin
include(":samples:{featureName}")
include(":samples:{featureName}:domain")
include(":samples:{featureName}:data")
```

## Output Format

For each file:
1. Show file path relative to project root
2. Show complete file content with all replacements
3. Organize by module: Domain → Data → Presentation
4. For settings.gradle.kts, show exact lines to add

## Validation Checklist

- [ ] Feature name extracted from template
- [ ] All screens from template generated
- [ ] Navigation flow matches template
- [ ] Domain models match template specifications
- [ ] Repository interface matches template
- [ ] Data layer implements fake/simulated API
- [ ] All namespaces updated correctly
- [ ] All packages updated correctly
- [ ] All project references updated
- [ ] Navigation connects all screens
- [ ] Form validation implemented (where the screen has forms)
- [ ] Error handling implemented
- [ ] Settings.gradle.kts includes all modules

## Notes

- Feature name: lowercase (e.g., `issue-creation`)
- Class names: PascalCase (e.g., `IssueCreation`, `RepositoryListing`)
- **One presentation module:** All screens live in a single module (e.g. `samples/habit`) under `presentation/{screenName}/` subpackages.
- **Adding screens to an existing feature:** Reuse the same module; add a new subpackage under `presentation/`, extend the repository interface and implementation if needed, then register the new pane and routes in `{FeatureName}Navigation.kt` and wire tab or flow intents.
- Use design system components from `samples.designSystem`
- Navigation ready to integrate into main app
- Follow MVI architecture patterns consistently
