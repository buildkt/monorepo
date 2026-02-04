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

The template contains (see **`samples/habit`** for the reference layout):
- `template/domain/` - Domain layer with models and repository interface
- `template/data/` - Data layer with repository implementation
- `template/feature/{screen-name}/` - One Android library module per screen (presentation/MVI)
- `template/app/` - Umbrella module: navigation graph and Hilt DI; the main app depends on this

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

## Template Structure Reference (see `samples/habit`)

One **domain**, one **data**, one **feature module per screen** under `feature/`, and one **app (umbrella)** module:

```
template/
├── domain/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/feature/featureName/domain/
│       ├── {ModelName}.kt
│       └── {FeatureName}Repository.kt
├── data/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/feature/featureName/data/
│       └── {FeatureName}RepositoryImpl.kt
├── feature/
│   └── {screen-name}/   (one subfolder per screen, kebab-case, e.g. add-habit, habit-list)
│       ├── build.gradle.kts
│       └── src/main/kotlin/com/buildkt/feature/featureName/presentation/{screenname}/
│           ├── {ScreenName}Pane.kt
│           ├── {ScreenName}UiState.kt
│           ├── {ScreenName}Reducer.kt
│           ├── {ScreenName}Intent.kt
│           └── SideEffects.kt
└── app/   (umbrella: navigation + Hilt only)
    ├── build.gradle.kts
    └── src/main/kotlin/com/buildkt/feature/featureName/
        ├── {FeatureName}Navigation.kt
        └── di/
            └── {FeatureName}Module.kt
```

## Target Structure for Multi-Screen Features (see `samples/habit`)

Use **separate Android library modules** and an **umbrella app module**:

```
samples/
└── {featureName}/
    ├── domain/
    │   ├── build.gradle.kts
    │   └── src/main/kotlin/com/buildkt/feature/{featureName}/domain/
    │       ├── {ModelName}.kt (models as specified)
    │       └── {FeatureName}Repository.kt
    ├── data/
    │   ├── build.gradle.kts
    │   └── src/main/kotlin/com/buildkt/feature/{featureName}/data/
    │       └── {FeatureName}RepositoryImpl.kt
    ├── feature/
    │   ├── {screen1}/   (e.g. add-habit, habit-list) — one Gradle module per screen
    │   │   ├── build.gradle.kts
    │   │   └── src/main/kotlin/com/buildkt/feature/{featureName}/presentation/{screen1}/
    │   │       ├── {Screen1Name}Pane.kt
    │   │       ├── {Screen1Name}UiState.kt
    │   │       ├── {Screen1Name}Reducer.kt
    │   │       ├── {Screen1Name}Intent.kt
    │   │       └── SideEffects.kt
    │   ├── {screen2}/
    │   │   └── ...
    │   └── {screenN}/
    │       └── ...
    └── app/   (umbrella: depends on domain, data, all feature/*; exposes navigation + Hilt)
        ├── build.gradle.kts
        └── src/main/kotlin/com/buildkt/feature/{featureName}/
            ├── {FeatureName}Navigation.kt
            └── di/
                └── {FeatureName}Module.kt
```

- **Screen module names:** kebab-case (e.g. `add-habit`, `habit-list`). Gradle project path: `:samples:{featureName}:feature:{screen-name}`; dependency: `projects.samples.{featureName}.feature.{screenNameCamelCase}` (e.g. `addHabit`, `habitList`).
- **Umbrella (app):** Depends on `domain`, `data`, and every `feature/{screen}`. Contains only `{FeatureName}Navigation.kt` (wires panes and routes) and `di/{FeatureName}Module.kt` (Hilt `@Module` that `@Provides` the repository). The **main app** (e.g. showcase-app) depends on `samples:{featureName}:app`.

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

Create `{FeatureName}Navigation.kt` in the **app** module (`samples/{featureName}/app/`). The repository is provided via Hilt (see `di/{FeatureName}Module.kt`); navigation receives it as a parameter (injected where the flow is composed).

```kotlin
fun NavGraphBuilder.{featureName}FlowNavigation(
    navController: NavController,
    route: String,
    repository: {FeatureName}Repository,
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
- `package com.buildkt.feature.featureName.presentation` → `package com.buildkt.feature.{featureName}.presentation.{screenName}` (screenName = subpackage, e.g. addhabit, habitlist)
- App module: `package com.buildkt.feature.{featureName}` for Navigation and `di.{FeatureName}Module`
- Update all imports accordingly

### Project Reference Replacements
- In **feature** modules: `projects.samples.{featureName}.domain`, `projects.samples.designSystem`, `projects.mvi.android`, etc.
- In **app** module: `api(projects.samples.{featureName}.domain)`, `api(projects.samples.{featureName}.feature.{screenNameCamelCase})` for each screen, `implementation(projects.samples.{featureName}.data)`

### Settings.gradle.kts
Add (one line per module; feature modules use kebab-case paths):
```kotlin
/* region: {featureName} */
include(":samples:{featureName}:app")
include(":samples:{featureName}:data")
include(":samples:{featureName}:domain")
include(":samples:{featureName}:feature:{screen1}")   // e.g. add-habit
include(":samples:{featureName}:feature:{screen2}")   // e.g. habit-list
// ... one include per feature screen
/* endregion: {featureName} */
```

## Output Format

For each file:
1. Show file path relative to project root
2. Show complete file content with all replacements
3. Organize by module: Domain → Data → Presentation
4. For settings.gradle.kts, show exact lines to add

## Validation Checklist

- [ ] Feature name extracted from template
- [ ] All screens from template generated (one `feature/{screen-name}/` module per screen)
- [ ] Domain and data modules created; app (umbrella) module with Navigation and Hilt module created
- [ ] Navigation flow matches template; `{FeatureName}Navigation.kt` lives in app module
- [ ] Domain models match template specifications
- [ ] Repository interface matches template
- [ ] Data layer implements fake/simulated API
- [ ] All namespaces and packages updated (including `com.buildkt.feature.{featureName}.presentation.{screenname}`)
- [ ] All project references updated (app depends on domain, data, and each feature; feature modules depend on domain, designSystem, mvi)
- [ ] Settings.gradle.kts includes app, data, domain, and every feature submodule
- [ ] Form validation implemented (where the screen has forms)
- [ ] Error handling implemented

## Notes

- Feature name: lowercase (e.g., `habit`, `issue-creation`)
- Class names: PascalCase (e.g., `AddHabit`, `HabitList`)
- **One feature module per screen:** Each screen is its own Gradle module under `samples/{featureName}/feature/{screen-name}/` (e.g. `add-habit`, `habit-list`). Package: `com.buildkt.feature.{featureName}.presentation.{screenname}`.
- **Umbrella app module:** `samples/{featureName}/app` contains only `{FeatureName}Navigation.kt` and `di/{FeatureName}Module.kt`. The main app depends on this module to get the flow and DI.
- **Adding screens to an existing feature:** Add a new `feature/{new-screen}/` module, extend the repository if needed, add it to app's dependencies and to `settings.gradle.kts`, then register the pane and route in `{FeatureName}Navigation.kt`.
- Use design system components from `samples.designSystem`
- Navigation is integrated by including the app module in the main app and composing `{featureName}FlowNavigation(..., repository)` (repository from Hilt where the graph is built).
- Follow MVI architecture patterns consistently
