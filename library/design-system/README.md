# Design System Module (`:library:design-system`)
This module contains the core components and visual foundations of the BuildKT design system.
It is built on top of **Material Design 3 Expressive** and provides an opinionated, consistent, and reusable set of
UI building blocks for all feature modules.

It is a Compose Multiplatform module for Android and desktop. Components live in `src/commonMain`; `src/androidMain` and
`src/desktopMain` hold only what differs per platform, such as dynamic color and `SystemBarsEffect` (Android only).

The primary goal of this module is to accelerate development and ensure visual consistency across
the entire application by providing smart, pre-configured Composables.

## Core Concepts
### 1. Theming with `ExtendedMaterialTheme`
The foundation of the design system is `ExtendedMaterialTheme`. It's a wrapper around the standard
`MaterialTheme` that provides additional capabilities:
*   **Automatic Dark/Light Mode:** It automatically applies the correct color scheme (`LightColorScheme` or `DarkColorScheme`) based on the system settings.
*   **Dynamic Color Support:** On Android 12+, it defaults to using `dynamicColor`, adapting the app's theme to the user's wallpaper for a more personal experience.
*   **Custom Token Injection:** It uses `CompositionLocalProvider` to inject custom design tokens, such as our spacing scale, making them accessible throughout the entire app.

**Usage:**
```kotlin
// In your Activity or root Composable
ExtendedMaterialTheme { /* Your app content goes here */ }
```

### 2. Design Tokens
Tokens are the primitive, named values that define the visual style of the design system.

#### Color (`tokens/Color.kt`)
We define explicit `lightColorScheme` and `darkColorScheme` instances. This ensures that our brand
colors are consistently applied and gives us a single place to update the look and feel of the entire application.

#### Palettes (`tokens/ColorPalettes.kt`)
An app with its own identity uses a fixed palette, with a light and a dark scheme, on every platform:
`ExtendedMaterialTheme(palette = ColorPalettes.Emerald) { … }`. pricetrack uses `Emerald` and habittrack uses `Ocean`.

#### Spacing (`tokens/Spacers.kt`)
We use a custom `Spacers` data class to define a consistent spacing scale (e.g., `extraSmall`, `small`, `medium`, `large`).
These tokens should be used for all padding and layout arrangements to ensure a harmonious visual rhythm.

**Usage:**
```kotlin
// Access spacers via the MaterialTheme extension property
val spacing = MaterialTheme.spacers.medium
Spacer(modifier = Modifier.height(spacing))
```

### 3. Smart Components
The real power of the design system comes from its "smart" components. These are opinionated wrappers
around base Material 3 Composables that are pre-configured with our theme's tokens and provide a simplified, consistent API.

#### `Button`
A wrapper for `Button`, `OutlinedButton`, and `TextButton` that automatically uses theme colors and
supports a built-in loading state. It uses the expressive shape scale (20dp corner radius) for a modern look.

*   **Variants:** `Primary` (filled), `Outlined` (outlined), `Text` (text).
*   **Features:** `isLoading` parameter to show a `CircularProgressIndicator` automatically.

**Usage:**
```kotlin
Button( onClick = { }, text = "Save", isLoading = state.isSaving )
```

#### `Text`
An opinionated wrapper for `Text` that enforces the use of our defined typographic styles, utilizing the expressive type scale.
*   **Variants:** `Display`, `Headline`, `Title`, `Body`, `BodySubtle`, `Label`.
*   **Features:** Provides a semantic API, automatically applies the correct `TextStyle`, and supports `AnnotatedString` for rich text.

**Usage:**
```kotlin
Text( text = "Welcome", style = TextStyle.Title)
```

#### `TopAppBar`
A wrapper for `TopAppBar` that is pre-configured with theme colors and automatically handles status bar icon contrast.

*   **Features:**
    *   Intelligently sets status bar icons to light or dark based on its own background color.
    *   Provides a simple `onBackClicked` overload for the most common use case.

**Usage:**
```kotlin
// In a Scaffold
val topBar = { TopAppBar( title = "Screen Title", onBackClicked = { /* navigate back */ } ) }
```

#### `TextField`
A wrapper for the Material 3 `TextField` that applies the expressive "underlined" style with a transparent container and theme-aligned shapes.

*   **Features:**
    *   Modern, underlined appearance with floating labels.
    *   Uses `ExpressiveShapes` (20dp corner radius for the top area).
    *   Manages displaying `supportingText` or an `errorText` with correct coloring and animations.

**Usage:**
```kotlin
TextField( value = state.email, onValueChange = {  }, label = "Email", errorText = "Invalid email" )
```

#### `ScreenScaffold`
A pre-configured scaffold for screens that combines a `TopAppBar`, loading state, and content area.

*   **Features:**
    *   Built-in loading overlay with `LoadingIndicator`
    *   Integrated `SnackbarHost` support
    *   Automatic back button handling

**Usage:**
```kotlin
ScreenScaffold(
    title = "Profile",
    isLoading = state.isLoading,
    onBackClicked = { onIntent(Intent.BackClicked) },
    snackbarHostState = snackbarHostState,
) {
    // Screen content
}
```

#### `ListItem`
A customizable list item component with support for leading/trailing content. For a modern, expressive UI, group related list items into sections using the `Card` component. When doing so, ensure the list items themselves have a transparent background to respect the card's styling.

**Usage:**
```kotlin
Card(modifier = Modifier.fillMaxWidth()) {
    ListItem(
        onClick = { /* ... */ },
        leadingContent = { IconBox(icon = icon) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    ) {
        Text(text = "Grouped Item 1")
    }
    ListItem(
        onClick = { /* ... */ },
        leadingContent = { IconBox(icon = icon) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    ) {
        Text(text = "Grouped Item 2")
    }
}
```

#### `EmptyState` / `ErrorState`
Components for displaying empty or error states with icons and messages.

**Usage:**
```kotlin
EmptyState(
    icon = Icons.Default.Inbox,
    title = "No items",
    message = "Add your first item to get started"
)
```

#### `LoadingIndicator`
A centered loading indicator for use during data loading.

#### `BottomNavigationBar`
A pre-configured bottom navigation bar using Material 3 styling.

#### `IconBox`
A container for icons with consistent sizing and styling.

## All Components

| Component | Description |
|-----------|-------------|
| `Button` | Primary, outlined, and text button variants with expressive shapes and loading state |
| `Text` | Semantic text with expressive styles (Display, Headline, Title, Body, etc.) and AnnotatedString support |
| `TextField` | Underlined expressive text field with error state support |
| `TopAppBar` | Themed top app bar with back button support |
| `ScreenScaffold` | Full screen scaffold with loading overlay |
| `ListItem` | Customizable list item with leading/trailing slots |
| `EmptyState` | Empty state display with icon and message |
| `ErrorState` | Error state display with retry action |
| `LoadingIndicator` | Centered circular progress indicator |
| `BottomNavigationBar` | Material 3 bottom navigation |
| `IconBox` | Consistent icon container |
| `ListItemPlaceholder` | Shimmer placeholder for list items |
| `SystemBars` | System bar color management |

## Showcase

Every component on one screen each, from the same code on Android and desktop:

```bash
./gradlew :library:design-system:showcase:desktop:run
./gradlew :library:design-system:showcase:android:installDebug
```

| Module | Role |
|--------|------|
| `showcase:shared` | The panes and their strings, in `commonMain`. A new component's pane goes here, into `ShowcasePane` and `ShowcaseContent`. |
| `showcase:android` | The app: a home list, then one pane at a time |
| `showcase:desktop` | The window: the list as a sidebar next to the pane, and a light/dark toggle |

## Contribution
When adding a new component to the design system, follow these principles:
1.  **Wrap, Don't Reinvent:** Create a wrapper around an existing Material 3 component.
2.  **Be Opinionated:** Pre-configure the component with our design tokens (colors, shapes, typography).
3.  **Simplify the API:** Create overloads and sensible defaults for the most common use cases (e.g., accepting a `String` for a text label).
4.  **Add Documentation:** Provide clear KDoc explaining the component's purpose and usage.
