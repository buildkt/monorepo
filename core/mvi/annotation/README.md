# MVI Annotation Module (`:core:mvi-annotation`)
This module provides a set of source-level annotations that are the cornerstone of the project's MVI 
and navigation architecture. These annotations do not contain any runtime logic; instead, they serve 
as markers for our KSP (Kotlin Symbol Processing) compilers to automate the generation of boilerplate code.

By using these annotations, developers can set up new screens and navigation flows with minimal manual 
effort, ensuring consistency and reducing errors.

## Core Annotations
### 1. `@NavigablePane`
Associates a Composable screen with its MVI `Reducer`, enabling the automatic generation of a 
lifecycle-aware `ViewModel` and the necessary navigation graph extensions.
-   **Target:** `@Target(AnnotationTarget.FUNCTION)`
-   **Usage:** Place this annotation on the main `@Composable` function that represents a screen (often called a "Pane").
-   **Processor:** The `:compiler:mvi-ksp` processor reads this annotation.

#### Parameters:
-   `reducer: KClass<*>`: A reference to the `Reducer` class responsible for the screen's business logic. 
The KSP processor uses the name of this class to infer the name of the `ViewModel` it generates 
(e.g., `RestaurantDetailReducer` -> `RestaurantDetailViewModel`).

#### Example:
```kotlin
@NavigablePane(reducer = RestaurantDetailReducer::class) 
@Composable 
fun RestaurantDetailPane( 
    state: RestaurantDetailUiState, 
    onIntent: (RestaurantDetailIntent) -> Unit
) { /* UI implementation */ }
```

### 2. `@GenerateConfigurationDsl`
Generates a full, type-safe DSL builder hierarchy for an annotated `Configuration` data class. 
This generated DSL is used to construct the application's navigation graph in a clean and declarative way.
-   **Target:** `@Target(AnnotationTarget.CLASS)`
-   **Usage:** Place this annotation on a `data class` that defines the navigation structure for a simple 
    screen or an aggregate flow of multiple screens.
-   **Processor:** The `:compiler:config-ksp` processor reads this annotation.

#### Structure Rules:
The annotated `data class` **must** follow a specific structure:
1.  It **must** have a `route: String` as one of its parameters. This defines the navigation destination.
2.  The remaining parameters can be one of two types:
    -   **Simple Screen:** A single `sideEffects` property, which must be a `data class` containing the `SideEffect` definitions for that screen.
    -   **Aggregate Screen (Flow):** A set of properties that are themselves other `Configuration` data classes. 
        This allows you to compose multiple screens into a larger, nested flow.

#### Example 1: Simple Screen Configuration
For a standalone screen, the configuration defines its route and links to its specific `SideEffects` data class.
```kotlin
// The configuration class for the screen 
@GenerateConfigurationDsl 
data class BuyerInfoConfiguration( 
    val route: String, 
    val sideEffects: BuyerInfoSideEffects
)

// Defines the side effects for the BuyerInfo screen 
data class BuyerInfoSideEffects(
    val validateName: SideEffect<...>,
    val saveBuyerInfo: SideEffect<...>,
)
```

#### Example 2: Aggregate Screen Configuration
For a flow that combines multiple screens, the configuration aggregates the configurations of its children.
```kotlin
// BillingInfo is a flow that contains BuyerInfo and Address screens. 
@GenerateConfigurationDsl 
data class BillingInfoConfiguration( 
    val route: String, 
    val buyerInfoScreen: BuyerInfoConfiguration, 
    /* Other children Configurations -> val addressScreen: AddressConfiguration */
)
```
