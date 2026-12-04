# App Specification Template

> Fill in this template to specify a new app. Use in conjunction with `docs/guides/feature-generation.md` to generate the app structure and code.

---

## App Overview

**Name:** `{APP_NAME}`
**Package:** `com.buildkt.{appname}`
**Description:** `{Brief description of what the app does}`

---

## Navigation Structure

### Bottom Navigation Tabs

> Define 2-5 tabs for the bottom navigation bar. Each tab should have a clear purpose.

| Tab | Icon | Description |
|-----|------|-------------|
| `{Tab1Name}` | `Icons.Outlined.{IconName}` | `{Brief description}` |
| `{Tab2Name}` | `Icons.Outlined.{IconName}` | `{Brief description}` |
| `{Tab3Name}` | `Icons.Outlined.{IconName}` | `{Brief description}` |

> Common icons: Home, Search, Add, AddBox, Person, AccountCircle, Settings, Favorite, ShoppingCart, Notifications, Menu

---

## Screens

> For each screen, fill in the following template:

### Screen: `{ScreenName}`

- **Route:** `{appname}/{screenname}` or `{appname}/{screenname}/{paramName}`
- **Type:** `{List | Detail | Form | Settings | Dashboard}`
- **Description:** `{What this screen does}`
- **Tab:** `{Which bottom nav tab, or "None" if accessed via navigation}`

**UI Elements:**
> List all visual components on this screen
- `{Element description}`
- `{Element description}`
- ...

**User Actions:**
> List all interactions and their outcomes
- `{Action}` → `{What happens}`
- `{Action}` → `{What happens}`
- ...

**Validation (if Form type):**
> List validation rules for form fields
- `{FieldName}`: `{validation rules}`
- ...

---

### Screen: `{ScreenName2}`
> Repeat the screen template for each screen...

---

## Domain Models

> Define your data models using Kotlin data classes

```kotlin
data class {ModelName}(
    val id: String,
    // Add fields as needed
    val {fieldName}: {Type},
    val {fieldName}: {Type},
)

// Optional: Define enums for categorical data
enum class {EnumName}(val displayName: String) {
    {VALUE1}("{Display Name 1}"),
    {VALUE2}("{Display Name 2}"),
}
```

### Model Definitions

| Model | Description | Key Fields |
|-------|-------------|------------|
| `{ModelName}` | `{What this model represents}` | `{field1}, {field2}, ...` |
| `{ModelName2}` | `{What this model represents}` | `{field1}, {field2}, ...` |

---

## Repository Interfaces

> Define the data operations needed for each domain model

```kotlin
interface {ModelName}Repository {
    // Read operations
    suspend fun getAll(): List<{ModelName}>
    suspend fun getById(id: String): {ModelName}?

    // Write operations
    suspend fun create(model: {ModelName}): {ModelName}
    suspend fun update(model: {ModelName})
    suspend fun delete(id: String)

    // Custom queries (add as needed)
    suspend fun getBy{Field}({field}: {Type}): List<{ModelName}>
    suspend fun search(query: String): List<{ModelName}>
}
```

### Repository Summary

| Repository | Description | Key Methods |
|------------|-------------|-------------|
| `{RepositoryName}` | `{What data it manages}` | `{method1}, {method2}, ...` |

---

## Navigation Flow

> Describe how screens connect to each other using ASCII art or bullet points

```
{StartScreen}
  │
  ├─── ({action}) ──► {Screen2}
  │                     │
  │                     └─── ({action}) ──► {Screen3}
  │
  └─── ({tab click}) ──► {Screen4}
```

Or use bullet format:
- `{Screen1}` → `{action}` → `{Screen2}`
- `{Screen2}` → `{action}` → `{Screen3}`
- ...

---

## Authentication Requirements

> Define when authentication is required (or write "None" if no auth needed)

**Authentication required for:**
- [ ] First app open
- [ ] `{Specific action, e.g., "Creating content"}`
- [ ] `{Specific action, e.g., "Making purchases"}`
- [ ] `{Specific action, e.g., "Accessing profile features"}`

**Auth screen features:**
- [ ] Login
- [ ] Registration
- [ ] Skip option (guest mode)
- [ ] Password reset
- [ ] Social login

---

## Settings & Preferences

> Define user-configurable settings (or write "None" if no settings needed)

| Setting | Type | Options | Default |
|---------|------|---------|---------|
| `{SettingName}` | `{Picker/Toggle/Input}` | `{Option1, Option2, ...}` | `{DefaultValue}` |
| Theme | Picker | Light, Dark, Auto | Auto |
| Language | Picker | Device Default, English, Spanish | Device Default |

---

## Sample Data

> Provide 3-5 examples of the main data type to help understand the app

| Field | Example 1 | Example 2 | Example 3 |
|-------|-----------|-----------|-----------|
| `{field1}` | `{value}` | `{value}` | `{value}` |
| `{field2}` | `{value}` | `{value}` | `{value}` |
| `{field3}` | `{value}` | `{value}` | `{value}` |

---

## Additional Features (Optional)

> List any additional features or integrations needed

- [ ] `{Feature, e.g., "Push notifications"}`
- [ ] `{Feature, e.g., "Offline support"}`
- [ ] `{Feature, e.g., "Image upload"}`
- [ ] `{Feature, e.g., "Share functionality"}`

---

## Reference Samples

> Reference existing samples in the codebase that should be used as patterns

| Feature | Reference |
|---------|-----------|
| `{FeatureName}` | `@samples/{appName}/feature/{featureName}` |

**Examples:**
- App structure & Navigation: `@samples/pricetrack:app`
- E-commerce patterns: `@samples/electronics`
- Grocery patterns: `@samples/supermarket`

---

## Data Strategy

> Define how data is fetched, cached, and synchronized offline

**Offline & Sync Strategy:**
- [x] Local-first (Room DB is single source of truth; reads and writes execute locally first)
- [x] Conflict Resolution (Last-Write-Wins based on `updatedAtMillis` timestamp vectors)
- [x] Background Sync (AndroidX WorkManager `SyncWorker` drains pending local queue when connected)
- [x] Soft Deletion (Tombstone `isDeleted = true` for offline deletions)

---

## Module Structure

> Expected output structure (auto-generated based on screens)

```
samples/{appname}/
├── app/                          # Launcher & Hilt Application
│   └── src/main/kotlin/com/buildkt/{appname}/app/
│       └── MainActivity.kt
├── composition/                  # Navigation & DI Composition Root
│   └── src/main/kotlin/com/buildkt/{appname}/composition/
│       ├── Application.kt
│       ├── navigation/
│       └── dependencies/
├── domain/                       # Domain models & repository interfaces
│   └── src/main/kotlin/com/buildkt/{appname}/domain/
│       ├── {Model1}.kt
│       ├── {Model2}.kt
│       └── repository/
│           ├── {Model1}Repository.kt
│           └── {Model2}Repository.kt
├── data/                         # Repository implementations & Sync
│   └── src/main/kotlin/com/buildkt/{appname}/data/
│       ├── {Model1}RepositoryImpl.kt
│       ├── local/
│       │   ├── {AppName}Database.kt
│       │   ├── {Model1}Dao.kt
│       │   ├── {Model1}Entity.kt
│       │   └── PendingSyncState.kt
│       ├── sync/
│       │   ├── ConflictResolver.kt
│       │   ├── SyncManager.kt
│       │   └── SyncWorker.kt
│       └── remote/
│           ├── {Model1}Dto.kt
│           └── {Model1}RemoteDataSource.kt
└── feature/
    ├── {screen1-name}/           # Each screen as a feature module
    │   └── src/main/kotlin/com/buildkt/{appname}/feature/{screen1name}/
    │       ├── {Screen1Name}Pane.kt
    │       ├── {Screen1Name}UiState.kt
    │       ├── {Screen1Name}Intent.kt
    │       ├── {Screen1Name}Reducer.kt
    │       └── SideEffects.kt
    └── {screen2-name}/
        └── ...
```

---

## Checklist Before Generation

Ensure you have provided:

- [ ] App name and package
- [ ] Bottom navigation structure (2-5 tabs)
- [ ] All screens with routes, types, UI elements, and actions
- [ ] Domain models with all fields
- [ ] Repository interfaces with required methods
- [ ] Navigation flow between screens
- [ ] Authentication requirements (if any)
- [ ] Settings/preferences (if any)
- [ ] Sample data for main models
- [ ] Reference samples for complex features
