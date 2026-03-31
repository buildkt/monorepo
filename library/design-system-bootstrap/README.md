# Design System Bootstrap

This module provides convenience wrappers and extended components that build on top of the core `design-system` module. It offers simplified APIs for common UI patterns, reducing boilerplate in feature modules.

## Purpose

While the `design-system` module provides flexible, low-level components, `design-system-bootstrap` offers higher-level abstractions with sensible defaults. Use this module when you need:

- Simplified APIs for common use cases
- Pre-configured component variants
- Reduced boilerplate for standard UI patterns

## Installation

```kotlin
dependencies {
    implementation(projects.library.designSystem)
    implementation(projects.library.designSystemBootstrap)
}
```

**Note:** This module depends on `design-system` transitively, but it's recommended to explicitly declare both dependencies for clarity.

## Components

### ListItem (String-based)

A convenience wrapper for `ListItem` that accepts string parameters directly instead of composable content blocks.

```kotlin
// Using design-system-bootstrap (simplified)
ListItem(
    firstLine = "123 Main Street",
    secondLine = "New York, NY",
    thirdLine = "United States",
    onClick = { /* handle click */ },
    leadingContent = { Icon(Icons.Default.LocationOn, "Address") },
)

// vs. design-system (flexible but more verbose)
ListItem(
    onClick = { /* handle click */ },
    leadingContent = { Icon(...) },
) {
    Text(text = "123 Main Street", style = TextStyle.Body)
    Text(text = "New York, NY", style = TextStyle.BodySubtle)
    Text(text = "United States", style = TextStyle.BodySubtle)
}
```

#### Parameters

| Parameter | Type | Description |
|-----------|------|-------------|
| `firstLine` | `String` | Primary text (required) |
| `secondLine` | `String?` | Secondary text (optional) |
| `thirdLine` | `String?` | Tertiary text (optional) |
| `onClick` | `(() -> Unit)?` | Click handler (optional) |
| `leadingContent` | `@Composable (RowScope.() -> Unit)?` | Leading slot content |
| `trailingContent` | `@Composable (RowScope.() -> Unit)?` | Trailing slot content |

## When to Use

| Scenario | Module |
|----------|--------|
| Need full control over list item content | `design-system` |
| Simple 1-3 line text list items | `design-system-bootstrap` |
| Custom composable content in list items | `design-system` |
| Standard address/contact display | `design-system-bootstrap` |

## Relationship to design-system

```
design-system-bootstrap
        │
        └── depends on ──► design-system
                                │
                                └── provides ──► Material 3 themed base components
```

The bootstrap module re-exports nothing from the design-system module. Import components from the appropriate package:

```kotlin
// Core components
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Text

// Bootstrap components
import com.buildkt.material3.bootstrap.components.ListItem
```
