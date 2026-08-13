# BuildKt MVI Annotations

This module contains the annotations used to drive the BuildKt MVI code generation process.

## Annotations

### `@MviScreen`
Marks a Composable function as the entry point for an MVI-powered screen.
- `uiState`: The KClass of your State data class.
- `intent`: The KClass of your Intent sealed hierarchy.
- `requiresInitialState`: Set to `true` if your state doesn't have a default constructor.

### `@MviSideEffects`
Marks a class as the container for business logic (side effects).
- `uiState`: The KClass of the screen's state.
- Triggers the generation of a Hilt module to bind the annotated class to the generated `SideEffectMap` interface.

### `@NavArgument`
Marks a parameter of an `@MviScreen` composable as a navigation argument. The processor will automatically extract it from the `NavBackStackEntry`.

---
For full documentation and usage instructions, see the [Main README](../README.md).
