# Product Guide: Building with BuildKT
Welcome to BuildKT. This guide provides a comprehensive roadmap for building production-ready Android features and applications
using our opinionated MVI framework and architecture.

## 🚀 The BuildKT Philosophy

BuildKT is designed for **speed**, **consistency**, and **AI-agent compatibility**. By following a strict multi-module, offline-first, MVI architecture,
we ensure that both human developers and AI agents (like Cursor or Windsurf) can reason about the codebase effectively.

---

## 🏗️ Architecture Stack
### 1. Multi-Module Structure
We follow a Clean Architecture approach where every feature is split into:
- **`app`**: The launcher/application module. Entry point of the app.
- **`composition`**: The composition root. Wires navigation, DI, and global theme.
- **`domain`**: Pure Kotlin. Models and repository interfaces. NO Android dependencies.
- **`data`**: Room database, API clients (Ktor), and Repository implementations.
- **`feature/<name>`**: Presentation layer (MVI). One module per screen.

### 2. Coroutines & Threading
- **Dispatchers**: Do not use `Dispatchers.IO` directly. Always inject them using `@IoDispatcher`, `@MainDispatcher`, or `@DefaultDispatcher` qualifiers.
- **Application Scope**: Use `@ApplicationScope` for long-running work tied to the application lifecycle.

### 3. MVI Presentation Layer
Each screen is governed by five standard components:
1. **`UiState`**: Immutable snapshot of the screen.
2. **`Intent`**: Sealed interface representing all user actions.
3. **`Reducer`**: Pure function transforming `State + Intent -> New State`.
4. **`SideEffects`**: The engine for async work (Network, DB, Navigation).
5. **`Pane`**: Pure Compose UI that observes state and emits intents.

---

## 🛠️ Step-by-Step: Building a New Feature
### Step 1: Define the Domain
Start with the "What" before the "How". Define your data models and the repository interface in the `domain` module.

```kotlin
// domain/src/main/kotlin/com/buildkt/product/domain/Product.kt
data class Product(val id: String, val name: String, val price: Double)

// domain/src/main/kotlin/com/buildkt/product/domain/repository/ProductRepository.kt
interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
    suspend fun refresh()
}
```

### Step 2: Implement the Data Layer (Offline-First & Conflict Resolution)
BuildKT mandates a **production-ready, local-first offline** strategy. The local database (Room) is your single source of truth.

1. **Entity Schema & Sync Tracking**:
   - Every Room `@Entity` must include sync metadata columns: `updatedAtMillis: Long`, `pendingSyncState: PendingSyncState` (`SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE`), and `isDeleted: Boolean`.
   - Filter out `isDeleted = 1` from all active UI queries in DAOs (`getPagedAll`, `getById`, search).

2. **Local-First Repository Mutations**:
   - All repository mutations (`create`, `update`, `delete`) write immediately to Room DB first with the appropriate `pendingSyncState` and `updatedAtMillis`. Soft deletes set `isDeleted = true` and `PENDING_DELETE`.
   - Operations return immediately to the UI without blocking on network response or failing on network disconnection.
   - After writing to Room, call `syncManager.requestSync()` to trigger background synchronization.

3. **Conflict Resolution (Last-Write-Wins - LWW)**:
   - Implement `ConflictResolver` to compare local `updatedAtMillis` vs remote `updatedAtMillis`.
   - If local pending edits exist (`pendingSyncState != SYNCED`) and local timestamp > remote timestamp: local state wins and is pushed to remote.
   - If remote timestamp >= local timestamp: remote state wins and overwrites local Room DB.

4. **Background Sync Engine (`SyncManager` + `SyncWorker`)**:
   - Implement a Hilt-injectable WorkManager `SyncWorker` configured with `NetworkType.CONNECTED` constraint.
   - `SyncManager` drains pending local queues (creates, updates, soft deletes), calls remote API endpoints, pulls remote updates, applies `ConflictResolver` LWW logic, and updates Room DB.

5. **Error Handling**:
   - Wrap all repository operations with `runDataCatching` (from the `data` layer's `ErrorMapper.kt`) and inject a `@IoDispatcher CoroutineDispatcher` for execution. This ensures all platform/library exceptions are mapped to a domain-level `AppError` and consistently propagated.

### Step 3: Scaffold the MVI Screen
Use the `@MviScreen` annotation on your `Pane`. This triggers KSP to generate the boilerplate needed for Hilt and Navigation.

```kotlin
@Composable
@MviScreen(
    uiState = ProductListUiState::class,
    intent = ProductListIntent::class
)
fun ProductListPane(
    state: ProductListUiState,
    onIntent: (ProductListIntent) -> Unit
) {
    // UI Implementation using Design System components
}
```

### Step 4: Write the Reducer & Side Effects
- **Logic Rule**: If it's a synchronous state change (e.g., updating a text field), put it in the **Reducer**.
- **Logic Rule**: If it touches a Repository, navigates, or performs validation, put it in **SideEffects**.

### Step 5: Wire Navigation
In the `composition` module (or feature composition root), use the generated DSL to wire everything together.

```kotlin
productListPane(navController, route = "products") {
    reducer = ProductListReducer
    sideEffects {
        paneLaunched = loadProducts(repository)
        itemClicked = navigateToRoute { _, intent -> "detail/${intent.id}" }
    }
}
```

---

## 🎨 UI & Design System
Building UI in BuildKT is about assembly, not just coding. We follow the **Material 3 Expressive** design language.
- **`library:design-system`**: Contains `ScreenScaffold`, `ExtendedMaterialTheme`, and specialized tokens for spacing and typography.
- **Expressive Styling**:
    - **Typography**: Use `TextStyle.Display` for prominent headers.
    - **Shapes**: Components like `Button` and `TextField` use larger corner radii (20dp).
    - **Fields**: Use the design system `TextField` for the expressive underlined style.
    - **Grouping**: Use the `Card` component to group related `ListItem` elements into sections. When nesting `ListItem` inside a `Card`, set the `ListItem`'s `containerColor` to `Color.Transparent` via `ListItemDefaults.colors(containerColor = Color.Transparent)`. This ensures visual consistency with the design system's expressive layout.
- **Loading States**:
    - **Lists/Details**: Use `ScreenScaffold(isLoading = state.isLoading)` to show a full-screen loading indicator while initial data is fetched.
    - **Root Navigation/Auth**: When determining the `startDestination` (e.g., Login vs. Home), use a nullable `Boolean?` for the authentication state in `MainUiState`. Show `ScreenScaffold(isLoading = true)` while the state is `null` to avoid UI flashes during app startup.
    - **Forms**: Do **NOT** use `ScreenScaffold(isLoading = ...)`. Instead, pass the loading state to individual components (e.g., `Button(isLoading = state.isLoading)` and `TextField(enabled = !state.isLoading)`). This allows the user to see the form content while an action (like "Saving") is in progress. Refer to `LoginPane.kt` in `apps/pricetrack` for an example.
- **Previews**: Every `Pane` must have a `@PreviewLightDark` at the bottom of the file covering Loading, Success, and Error states.
- **Error Resolution**: Use `@Composable` extension functions on `AppError` within your `Pane` file to resolve errors into localized strings (e.g., `AppError.asString()`).

### 4. Search Pattern
Choose between two primary search implementations:
1. **Inline Filter**: Use for simple lists where the search input lives within the list screen (e.g., in a `TextField` above the list).
2. **Dedicated Search Pane**: Use for complex apps (like Gmail or PriceTrack) where the search experience requires its own screen.
    - Trigger search from an icon in the `TopAppBar`.
    - Use `SurfaceTopAppBarSearch` in the search pane to provide a focused, full-screen input experience.
    - Implement debounced results (300ms) to optimize repository calls.

### 5. Authentication & Identity
Authentication features must provide a simplified, production-ready experience:
- **Biometrics & Passkeys**: Always implement `CredentialManager` and `androidx.biometric` out of the box.
- **Activity Context**: Use `ActivityProvider` from `:library:activity-provider` in `SideEffects` to obtain the required `Activity` context for identity APIs.
- **Autofill**: Annotate email and password `TextField`s with `semantics { contentType = ContentType.EmailAddress }` and `Password` to enable system-level autocomplete suggestions.
- **Auto-Login**: Trigger automatic credential retrieval in `LaunchedEffect(Unit)` using an `AutoBiometricLogin` intent.

---

## 🤖 Working with AI Agents
BuildKT is optimized for AI assistance. When asking an agent to build a feature:
1. **Reference `AGENTS.md`**: It provides the project map.
2. **Use the Spec**: Copy `docs/specs/_TEMPLATE_FEATURE_SPEC.md` and fill it out.
3. **Prompt Example**: *"Implement the feature in @docs/specs/my-feature.md following the patterns in @docs/guides/feature-generation.md and using @apps/pricetrack as a reference."*

---

## 📜 Checklist for Production-Ready Features
- [ ] **Domain**: Pure Kotlin, no Android imports.
- [ ] **Data**: Repository implements a local-first offline strategy with `PendingSyncState`, `updatedAtMillis`, `ConflictResolver` (LWW), WorkManager `SyncWorker`, and uses `runDataCatching` for error mapping.
- [ ] **MVI**: Reducer is a PascalCase `val`, SideEffects are pure and testable.
- [ ] **UI**: Uses `ScreenScaffold` and handles loading/error states correctly (individual component loading for forms, full-screen for lists).
- [ ] **DI**: Hilt modules provided for Database and Repositories.
- [ ] **Tests**: Reducer and SideEffects have unit tests.
- [ ] **Strings**: All hardcoded strings moved to `strings.xml` with proper prefixing.

---

## 📚 Reference Implementations
- **`samples/pricetrack`**: Comprehensive example of multi-feature navigation, Room, and the canonical `app` module structure.
- **`samples/electronics`**: E-commerce app with complex navigation and multiple features.
- **`samples/supermarket`**: Grocery shopping app with cart and orders.
