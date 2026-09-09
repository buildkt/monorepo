# Accessibility Guide

This guide outlines accessibility best practices for the BuildKT monorepo.

## Core Principles

1. **Content Descriptions** - All interactive elements must have meaningful content descriptions
2. **Touch Targets** - Minimum 48dp touch target size
3. **Color Contrast** - WCAG AA compliance (4.5:1 for normal text, 3:1 for large text)
4. **Focus Order** - Logical keyboard/screen reader navigation
5. **State Announcements** - Changes in state should be announced

## Compose Accessibility Modifiers

### Content Descriptions

```kotlin
// For icons
Icon(
    imageVector = Icons.Default.Add,
    contentDescription = stringResource(R.string.add_item_description),
)

// For decorative elements (no content description needed)
Icon(
    imageVector = Icons.Default.Star,
    contentDescription = null, // Explicitly null for decorative
)

// For images
Image(
    painter = painterResource(R.drawable.product),
    contentDescription = stringResource(R.string.product_image_description, product.name),
)
```

### Semantic Properties

```kotlin
// For custom clickable composables
Box(
    modifier = Modifier
        .clickable(onClick = onClick)
        .semantics {
            contentDescription = "Product: ${product.name}, Price: ${product.price}"
            role = Role.Button
        }
)

// For state announcements
Box(
    modifier = Modifier.semantics {
        stateDescription = if (isSelected) "Selected" else "Not selected"
    }
)
```

### Headings

```kotlin
Text(
    text = "Section Title",
    modifier = Modifier.semantics { heading() },
    style = MaterialTheme.typography.headlineMedium,
)
```

### Merge Descendants

```kotlin
// For list items - merge child semantics
ListItem(
    modifier = Modifier.semantics(mergeDescendants = true) {
        contentDescription = buildString {
            append(item.title)
            append(", ")
            append(item.subtitle)
        }
    },
    headlineContent = { Text(item.title) },
    supportingContent = { Text(item.subtitle) },
)
```

### Live Regions

```kotlin
// For dynamic content that should be announced
Text(
    text = errorMessage,
    modifier = Modifier.semantics {
        liveRegion = LiveRegionMode.Polite
    }
)
```

## Touch Target Size

```kotlin
// Ensure minimum 48dp touch target
IconButton(
    onClick = onClick,
    modifier = Modifier.size(48.dp), // Minimum size
) {
    Icon(
        imageVector = Icons.Default.Settings,
        contentDescription = "Settings",
        modifier = Modifier.size(24.dp), // Visual size
    )
}
```

## Testing Accessibility

### Manual Testing

1. Enable TalkBack on Android device
2. Navigate through the app using gestures
3. Verify all elements are announced correctly
4. Check logical focus order

### Automated Testing

```kotlin
@Test
fun `verify content descriptions are set`() {
    composeTestRule.setContent {
        MyScreen()
    }

    composeTestRule
        .onNodeWithContentDescription("Add item")
        .assertExists()
        .assertIsEnabled()
}

@Test
fun `verify button is clickable and has role`() {
    composeTestRule.setContent {
        MyButton(onClick = {})
    }

    composeTestRule
        .onNode(hasClickAction() and hasContentDescription("Submit"))
        .assertExists()
}
```

## Common Patterns

### Loading States

```kotlin
if (state.isLoading) {
    CircularProgressIndicator(
        modifier = Modifier.semantics {
            contentDescription = "Loading content"
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }
    )
}
```

### Error States

```kotlin
if (state.error != null) {
    Text(
        text = state.error,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Assertive
            error(state.error)
        }
    )
}
```

### Form Fields

```kotlin
TextField(
    value = state.email,
    onValueChange = { onIntent(Intent.EmailChanged(it)) },
    label = { Text("Email") },
    isError = state.emailError != null,
    modifier = Modifier.semantics {
        if (state.emailError != null) {
            error(state.emailError)
        }
    }
)
```

### Toggle States

```kotlin
Switch(
    checked = state.isEnabled,
    onCheckedChange = { onIntent(Intent.ToggleEnabled) },
    modifier = Modifier.semantics {
        stateDescription = if (state.isEnabled) "Enabled" else "Disabled"
    }
)
```

## Design System Components

The design system provides accessible-by-default components:

| Component | Accessibility Features |
|-----------|----------------------|
| `ScreenScaffold` | Proper heading structure, back button semantics |
| `ListItem` | Merged semantics, click action roles |
| `TextField` | Label association, error announcements |
| `Button` | Role, enabled state, content description |
| `IconBox` | Content description handling |

## Checklist

Before releasing a feature:

- [ ] All icons have content descriptions (or explicit `null` for decorative)
- [ ] Interactive elements have minimum 48dp touch target
- [ ] Color contrast meets WCAG AA
- [ ] Form fields have visible labels
- [ ] Error messages are announced via live regions
- [ ] Loading states have progress indicator semantics
- [ ] List items have merged semantics
- [ ] Focus order is logical
- [ ] Headings are marked semantically
- [ ] Manual TalkBack testing completed
