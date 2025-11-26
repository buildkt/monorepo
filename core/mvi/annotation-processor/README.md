# MVI Annotation Processor (`:core:mvi-annotation-processor`)
This module is the engine of the entire MVI and navigation scaffolding system. It contains a unified KSP 
(Kotlin Symbol Processing) `SymbolProcessor` that reads the annotations from the `:core:mvi-annotation` 
module and automatically generates the vast majority of the boilerplate code required to set up a new screen.

The primary goal of this processor is to enforce architectural consistency and dramatically accelerate 
development by automating the creation of `ViewModel`s, `NavGraphBuilder` extensions, and type-safe navigation DSLs.

## Core Responsibilities
This module contains a single, unified `MviScaffoldingProcessor` that handles two key annotations in a specific order:

### 1. Processing `@GenerateConfigurationDsl`
When the processor finds a data class annotated with `@GenerateConfigurationDsl`, it performs the following actions:
*   **Validates the Structure:** It ensures the annotated class is a `data class` and follows the architectural rules (e.g., contains a `route` property).
*   **Generates a Type-Safe DSL:** It creates a full hierarchy of builder classes (`YourConfigurationBuilder`) and a top-level DSL function (`yourConfiguration { ... }`).
*   **Handles Nesting:** It intelligently detects whether a property is a simple `sideEffects` data class or a nested `Configuration` for a larger flow, generating the appropriate builder logic for each. This allows for the composition of complex navigation graphs from smaller, reusable parts.
*   **Generates `build()` Methods:** The generated builders include a `build()` method that constructs the final, immutable `Configuration` object.

This generated DSL is what feature modules and navigation catalogs use to define the app's navigation graph in a 
clean, declarative, and compile-time-safe way.

### 2. Processing `@NavigablePane`
After processing configurations, the processor finds Composable functions annotated with `@NavigablePane`. 
For each one, it performs two major code generation tasks:

#### A. ViewModel Generation
*   **Infers Types:** It inspects the `Reducer` class provided in the annotation (`@NavigablePane(reducer = YourReducer::class)`) to determine the `State` and `Intent` types.
*   **Generates the ViewModel:** It creates a `YourReducerViewModel` class that extends `:core:mvi-android`'s `ViewModel`. This generated class is automatically wired to the specified `Reducer`.
*   **Generates a ViewModel Factory:** It creates a `ViewModel.Factory` inside the generated `ViewModel`. This factory takes the screen's `SideEffects` data class as a parameter, allowing for the correct injection of dependencies into the `Reducer`.

#### B. Navigation Boilerplate Generation
*   **Generates NavGraphBuilder Extension:** It creates an extension function on `androidx.navigation.NavGraphBuilder` (e.g., `fun NavGraphBuilder.yourPane(...)`).
*   **Wires Everything Together:** This generated function contains the complete logic for a `composable` screen:
    *   It defines the route using the `route` from the corresponding `Configuration` object.
    *   It instantiates the generated `ViewModel` using its `Factory` and the `sideEffects` from the `Configuration`.
    *   It sets up a `LaunchedEffect` to collect and handle one-shot navigation events.
    *   It collects the `StateFlow` from the `ViewModel`.
    *   It calls the original `@NavigablePane`-annotated Composable, passing in the state, the `onIntent` callback, and any navigation arguments extracted from the `NavBackStackEntry`.

## The Unified Processing Workflow
The processor is designed to work in a specific, two-phase process within a single KSP round to ensure correctness:

1.  **Configuration Phase:** It first finds and processes all `@GenerateConfigurationDsl` annotations. 
    This guarantees that all navigation DSL builders are generated and available.
2.  **Scaffolding Phase:** It then processes all `@NavigablePane` annotations. The code generated in 
    this phase relies on the `Configuration` classes and the DSL builders created in the first phase.

By unifying these steps into a single processor, we ensure a predictable and robust code generation pipeline, 
avoiding potential race conditions or the need for multiple KSP rounds.

## How to Use
This module is not used directly by feature modules. Instead, it is applied to the build process using the 
`ksp` dependency configuration in the `build.gradle.kts` file of any module that contains `@NavigablePane` or 
`@GenerateConfigurationDsl` annotations.

**Example `build.gradle.kts` in a feature module:**
```kotlin
alias(libs.plugins.ksp)

dependencies {
    implementation(projects.core.mviAnnotation)
    
    ksp(projects.core.mviAnnotationProcessor)
}
```
