# BuildKt MVI Android

This module provides Android-specific implementations and helpers for the BuildKt MVI framework.

## Key Features

- **`MviViewModel`**: An abstract base `ViewModel` that hosts the MVI engine and survives configuration changes.
- **Navigation Integration**: A bridge between MVI `NavigationEvent`s and the Jetpack Navigation Component.
- **`CollectNavigationEvents`**: A Composable helper to handle one-shot navigation events safely.
- **SavedState Support**: Integration with `SavedStateHandle` for passing results between screens.
- **Time-Travel Debugging**: A built-in overlay for inspecting state history and replaying intents.

## Usage

This module is typically used in conjunction with the [Annotation Processor](../annotation-processor) which generates the concrete `ViewModel` and `NavGraphBuilder` extensions for your screens.

---
For full documentation and usage instructions, see the [Main README](../README.md).
