I’m using a custom MVI architecture in Android with the following structure and abstractions:

```
feature/
├── Intent.kt // sealed interface representing user and system actions
├── UiState.kt // state data class used in Compose
├── Reducer.kt // pure function: (state, intent) -> newState
├── Middlewares.kt // Middleware<Intent, SubIntent> runs side-effects
├── ViewModel.kt // extends my custom ViewModel<Intent, State>
├── Module.kt // Hilt DI module for ViewModel dependencies
├── Navigation.kt // defines a composable route for the screen
└── Pane.kt // the actual Composable screen, using state and callbacks
```

## Custom abstractions and conventions
### MVI
- Middleware is a class with the factory function of type:
```kotlin
inline fun <State : Any, reified ParentIntent : Any, reified Intent : Any> Middleware(
    noinline emit: suspend IntentScope<State, ParentIntent>.(intent: Intent) -> Unit
)
```

- IntentScope<I> allows:
```
interface IntentScope<State : Any, Intent : Any> {
    val state: State
    fun dispatch(intent: Intent)
}
```

- The ViewModel is:
```
import com.fabrik.mvi.Middleware
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel

class MyViewModel @Inject constructor(
    reducer: Reducer<State, ParentIntent>,
    @CardFormMiddleware middlewares: Set<@JvmSuppressWildcards Middleware<State, ParentIntent, *>>
) : ViewModel<State, ParentIntent>(
    initialUiState = State(),
    reducer = reducer,
    middlewares = middlewares
)
```

- Reducer is:
```
fun interface Reducer<State : Any, Intent : Any> {
    operator fun invoke(state: State, intent: Intent): State
}
```

- Middleware is provided via:
```
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class <Feature>Middleware

@Provides
@IntoSet
@FeatureMiddleware
fun provideMiddleware(): Middleware<State, Intent, *> = ...
```

- UI is built using Jetpack Compose, and the Pane Composable receives state and lambdas for each user action.
```
@Composable
fun <Feature>Pane(
    state: <Feature>State,
    // callbacks if needed
    modifier: Modifier = Modifier,
)
```

### Design system
#### Theme
```
fun Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Dynamic color is available on Android 12+
    spacers: Spacers = DefaultSpacers,
    content: @Composable () -> Unit
) 
```

#### Spacers
```
val MaterialTheme.spacers: Spacers
    @Composable get() = LocalSpacers.current

val LocalSpacers = staticCompositionLocalOf { DefaultSpacers }

val DefaultSpacers = Spacers(
    none = 0.dp,
    xs = 4.dp,
    sm = 8.dp,
    md = 16.dp,
    lg = 32.dp,
    xl = 48.dp,
)
```

### Components
```
package com.fabrik.design.component

fun DecoratedTextField(
    label: @Composable () -> Unit,
    textField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    helperText: (@Composable () -> Unit)? = null,
    error: (@Composable () -> Unit)? = null,
) 

fun TextFieldError(
    text: String,
    modifier: Modifier = Modifier,
)

fun TextFieldHelperText(
    text: String,
    modifier: Modifier = Modifier,
)

fun TextFieldHint(
    text: String,
    modifier: Modifier = Modifier,
)

fun TextFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
)

```

## Feature to generate
Create a fully implemented feature screen for set the billing info, including all validation logic, 
reducer state updates, middleware side effects (validation, saving, error handling), navigation behavior, 
and UI with error messages. The code should be complete, idiomatic, and production-ready — not just placeholder files.

The result should be a working Android module, ready to be plugged into a Compose app, requiring no additional boilerplate.

### Behavior requirements:
- The screen contains input fields with validation when the user press the button to confirm the action.
- Fields show their individual error messages on validation failure.
- When user submits:
  - If the form is invalid → show validation errors. 
  - If valid → show loading state, save (can be mocked), go back, and show snackbar. 
  - If an error occurs during save, show the error in UI.
- Repository can be mocked, no real networking required.
- Show snackbar and navigation behavior clearly in Navigation file.
- Use material3 theme components, or components from the design system.

## Deliverables
Generate an android module using idiomatic Kotlin, Compose Material (or M3), and match production-quality standards.
The android module has the following structure:
```
feature/
├── consumer-rules.pro
├── build.gradle.kts
└── src/main/kotlin
       └── com.fabrik.form.<feature>
              ├── <generated files>
```

The `build.gradle.kts` should be based on the following code snippet :
```
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.<feature>"
}

dependencies {
    implementation(projects.libraries.designSystem)
    implementation(projects.libraries.mvi)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)

    debugImplementation(libs.androidx.ui.tooling)
    
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
```

The files should be delivered as a zip file.