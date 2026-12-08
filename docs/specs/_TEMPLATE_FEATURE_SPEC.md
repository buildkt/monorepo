# Product Specification: {App or Feature Name}

**Status:** Draft | Ready for Design | Ready for Implementation | Done
**Target:** {e.g., `samples/new-app` or `samples/pricetrack:feature:new-feature`}
**Author / Date:** {Name}, {YYYY-MM-DD}

---

## 🎯 Executive Summary
{Provide a concise overview of the product. What is the core value proposition? What problem are we solving? Who is the target audience?}

## 🏗️ Architecture & Scope
- **App/Feature Type:** {Full App | Add-on Feature | Refactor}
- **Module Structure:** {Expected modules, e.g., `:domain`, `:data`, `:feature:list`, `:feature:detail`}
- **Offline Strategy:** {Offline-first (Room) | Cache-first | Remote-only}
- **Authentication:** {Required | Optional | None}

---

## 👤 User Experience
### Actors
- **Primary:** {e.g., Guest User, Premium Subscriber}
- **Secondary:** {e.g., Support Admin}

### User Flows & Stories
1. **{Flow Name}:** {Step-by-step interaction}
   - *Example:* User opens app → Sees list → Taps item → Views detail.
2. **{Flow Name}:** ...

### Screens (MVI Panes)
| Screen Name | Route | Purpose | Key UI Components | Primary Intents |
|-------------|-------|---------|-------------------|-----------------|
| `{Name}Pane` | `{path}` | {What it does} | {Buttons, Lists, etc.} | {Add, Delete, Click} |

> [!TIP]
> Use **Material 3 Expressive** design patterns. Headers should use `TextStyle.Display`, and buttons/fields should use `ExpressiveShapes` (20dp corners).

### Visual Reference
Add screenshots or wireframes to `docs/specs/{short-name}/images/`.
- `![List Screen](images/01-list.png)`
- `![Form Screen](images/02-form.png)`

---

## 📊 Data & Domain Logic
### Domain Models
```kotlin
data class {ModelName}(
    val id: String,
    val {fieldName}: {Type},
    // ...
)
```

### Repository Operations
- `observe{Models}(): Flow<List<{Model}>>`
- `refresh{Models}(): Result<Unit>`
- `save{Model}(model: {Model}): Result<Unit>`

### Error Handling Strategy
- Use `AppError` sealed interface in `domain`.
- Map exceptions in `data` layer using `runDataCatching`.
- Resolve to localized strings in the `Pane`.

---

## ✅ Acceptance Criteria
- [ ] Feature complies with `docs/guides/feature-generation.md` patterns.
- [ ] Offline-first implementation with Room.
- [ ] MVI structure (UiState, Intent, Reducer, SideEffects) implemented.
- [ ] UI uses `ScreenScaffold` and handles Loading/Error states.
- [ ] Unit tests for Reducers and SideEffects.
- [ ] All strings are localized in `strings.xml`.

---

## 🚫 Non-Goals & Out of Scope
- {What are we NOT building in this phase?}

---

## ❓ Open Questions
- {Ambiguities or decisions pending user/design input.}
