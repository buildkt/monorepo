# Feature Generation Guide

Generate production-ready feature modules following Clean Architecture with MVI pattern. Reference implementation: `samples/habit`.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────┐
│                        app (Composition Root)                        │
│  - Hilt DI module: provides Database, DAOs, Repositories            │
│  - Navigation graph: wires screens with reducers and side effects   │
└─────────────────────────────────────────────────────────────────────┘
                                    │
        ┌───────────────────────────┼───────────────────────────┐
        ▼                           ▼                           ▼
┌───────────────────┐   ┌───────────────────┐   ┌───────────────────┐
│  feature/screen1  │   │  feature/screen2  │   │  feature/screenN  │
│  (Presentation)   │   │  (Presentation)   │   │  (Presentation)   │
│  MVI: Pane, State │   │  MVI: Pane, State │   │  MVI: Pane, State │
│  Intent, Reducer  │   │  Intent, Reducer  │   │  Intent, Reducer  │
│  SideEffects      │   │  SideEffects      │   │  SideEffects      │
└─────────┬─────────┘   └─────────┬─────────┘   └─────────┬─────────┘
          │                       │                       │
          └───────────────────────┼───────────────────────┘
                                  ▼
                    ┌─────────────────────────┐
                    │        domain           │
                    │  - Repository interfaces│
                    │  - Domain models        │
                    │  - Pure Kotlin (no      │
                    │    Android dependencies)│
                    └────────────┬────────────┘
                                 ▲
                                 │ implements
                    ┌────────────┴────────────┐
                    │         data            │
                    │  - Repository impl      │
                    │  - local/ (Room DB)     │
                    │    - Database           │
                    │    - DAOs               │
                    │    - Entities + mappers │
                    │  - remote/ (optional)   │
                    │    - API interfaces     │
                    │    - DTOs + mappers     │
                    └─────────────────────────┘
```

## Key Principles

### 1. Offline-First Data Layer
The data layer implements an **offline-first** pattern:
- Local database (Room) is the **single source of truth**
- Repository reads from and writes to local database
- Remote sync is optional and easily extensible

```kotlin
// Pattern: Repository uses DAO directly for offline-first
class FeatureRepositoryImpl(
    private val featureDao: FeatureDao,
) : FeatureRepository {

    override suspend fun getAll(): List<DomainModel> =
        featureDao.getAll().map { it.toDomain() }

    override suspend fun create(model: DomainModel): DomainModel {
        val withId = model.copy(id = UUID.randomUUID().toString())
        featureDao.insert(withId.toEntity())
        return withId
    }
}

// To add remote sync later, inject RemoteDataSource:
class FeatureRepositoryImpl(
    private val featureDao: FeatureDao,
    private val remoteDataSource: FeatureRemoteDataSource? = null, // Optional
) : FeatureRepository {

    override suspend fun getAll(): List<DomainModel> {
        // Try remote sync, fallback to local
        remoteDataSource?.let { remote ->
            runCatching { remote.fetchAll() }
                .onSuccess { items -> featureDao.insertAll(items.map { it.toEntity() }) }
        }
        return featureDao.getAll().map { it.toDomain() }
    }
}
```

### 2. Business Logic Separation
Business logic belongs in **SideEffects** and **domain layer**, NOT in the Pane (UI):

| Layer | Responsibility |
|-------|---------------|
| **Pane.kt** | Pure UI rendering. Receives state, emits intents. NO business logic. |
| **Reducer.kt** | Pure state transformation. Synchronous, no side effects. |
| **SideEffects.kt** | Business logic, validation, async operations, repository calls. |
| **Repository** | Data access abstraction. Can contain data-related business logic. |
| **Domain models** | Core business entities with derived properties. |

**Bad example (business logic in Pane):**
```kotlin
@Composable
fun FeaturePane(state: UiState, onIntent: (Intent) -> Unit, ...) {
    // ❌ WRONG: Validation logic in UI
    val isValid = state.title.isNotBlank() && state.title.length >= 3
    Button(enabled = isValid, onClick = { ... })
}
```

**Good example (business logic in SideEffects/UiState):**
```kotlin
// UiState has derived property
data class UiState(val title: String = "", val titleError: String? = null) {
    val isFormValid: Boolean get() = title.isNotBlank() && titleError == null
}

// SideEffects handles validation
val validateTitle = sideEffect<UiState, Intent> { state, _ ->
    val error = when {
        state.title.isBlank() -> "Title is required"
        state.title.length < 3 -> "Title must be at least 3 characters"
        else -> null
    }
    Intent.TitleValidationResult(error)
}

// Pane just uses the derived property
@Composable
fun FeaturePane(state: UiState, onIntent: (Intent) -> Unit, ...) {
    Button(enabled = state.isFormValid, onClick = { ... })
}
```

### 3. MVI Pattern
Each feature screen follows MVI with 5 files:

1. **{ScreenName}UiState.kt** - Immutable state with derived properties
2. **{ScreenName}Intent.kt** - Sealed interface of user actions
3. **{ScreenName}Reducer.kt** - Pure state transformation (PascalCase `val` property)
4. **SideEffect.kt** - Async operations and business logic (singular, not "SideEffects")
5. **{ScreenName}Pane.kt** - Composable UI

**File Naming Convention:** Always prefix files with the screen name for clarity (e.g., `ProfilePane.kt`, not `Pane.kt`). This makes it easier to identify files in search results and prevents ambiguity in larger codebases.

**Annotation @MviScreen:** Use `@MviScreen` on the Pane composable to trigger code generation.
- `uiState`: The state class.
- `intent`: The intent interface.
- `generateNavigation`: (Optional) Defaults to `true`. Set to `false` if you want to implement the navigation wiring manually (useful for composition roots like `MainPane`).

**Reducer Definition:** Define reducers as PascalCase `val` properties, not functions:
```kotlin
// ✅ Correct
val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent -> ... }

// ❌ Incorrect
fun profileReducer(): Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent -> ... }
```

### 4. Design System Dependencies

Feature modules should depend on the design system for consistent UI components:

```kotlin
dependencies {
    implementation(projects.library.designSystem)
}
```

The **`designSystem`** module provides:
- Material 3 themed components (`ScreenScaffold`, `Button`, `TextField`, etc.)
- Custom theme tokens (`spacers`, etc.)
- Reusable UI components (`ListItem`, `Text`, `IconBox`, etc.)
- Convenience overloads for common patterns (e.g., `ListItem` with `firstLine`, `secondLine`, `thirdLine` parameters)

### 5. Compose Previews

Always provide Compose Previews for each Pane, covering different states (e.g., Success, Loading, Error, Empty).

**Preview Standards:**
- Use the `@PreviewLightDark` annotation for all previews.
- Wrap the Pane in `ExtendedMaterialTheme` (from `com.buildkt.material3`) to ensure correct styling.
- Previews should be `private` and located at the bottom of the Pane file.
- Provide separate preview functions for significantly different UI states.

**Example Preview:**
```kotlin
@PreviewLightDark
@Composable
private fun {ScreenName}PanePreview_Success() {
    ExtendedMaterialTheme {
        {ScreenName}Pane(
            state = {ScreenName}UiState(
                isLoading = false,
                items = listOf(ItemUiModel(id = "1", displayName = "Sample"))
            ),
            onIntent = {}
        )
    }
}
```

### 6. Centralized Bottom Navigation
For apps with multiple top-level features, the `BottomNavigationBar` should be centralized in the composition root (e.g., `MainPane`)
rather than implemented individually in each feature module. This keeps feature modules clean and simplifies state management for global navigation.

**Key Components:**
1.  **MainUiState**: Tracks the currently active tab using an enum.
2.  **MainIntent**: Provides a single intent for tab switching.
3.  **MainReducer**: Updates the state and prevents redundant navigation by checking if the clicked tab is already active.
4.  **MainPane**: Hosts the `NavHost` and `ScreenScaffold` with the `BottomNavigationBar`, reacting to state changes to perform navigation.
5.  **MainSideEffects**: Defines the side effect when a tab is selected.

**Implementation Example:**

```kotlin
// MainUiState.kt
data class MainUiState(
    val selectedTab: MainTab = MainTab.Home
)

enum class MainTab { Home, Search, Profile }

// MainIntent.kt
sealed interface MainIntent {
    data class TabSelected(val tab: MainTab) : MainIntent
}

// MainReducer.kt
val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }
    }
}

// MainPane.kt
@Composable
fun MainPane(state: MainUiState, onIntent: (MainIntent) -> Unit) {
    val navController = rememberNavController()

    ScreenScaffold(
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { onIntent(MainIntent.TabSelected(MainTab.Home)) },
                        icon = Icons.Outlined.Home,
                        selected = state.selectedTab == MainTab.Home
                    )
                },
                // ... other items
            )
        }
    ) {
        NavHost(navController, startDestination = "home") {
            // ... feature navigation
        }
    }
}

// MainSideEffects.kt
@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(sessionManager: SessionManager) : MainSideEffectMap() {

    override val tabSelected: SideEffect<MainUiState, MainIntent> = SideEffect { state, intent ->
        if (intent !is MainIntent.TabSelected || state.selectedTab == intent.tab) {
            SideEffectResult.NoOp
        } else {
            val route = when (intent.tab) {
                MainTab.Home -> PriceTrackRoute.Home.route
                MainTab.Search -> PriceTrackRoute.Search.route
                MainTab.Profile -> PriceTrackRoute.Profile.route
            }
            SideEffectResult.Navigation(event = NavigationEvent.To(route))
        }
    }
}
```

---

## Module Structure

```
apps/{featureName}/
├── app/                                    # Composition root
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/{featureName}/app/
│       ├── {FeatureName}Navigation.kt      # Navigation graph
│       └── di/
│           └── DataModule.kt               # Hilt DI module
│
├── domain/                                 # Pure Kotlin domain layer
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/{featureName}/domain/
│       ├── {ModelName}.kt                  # Domain models
│       └── repository/
│           └── {FeatureName}Repository.kt  # Repository interface
│
├── data/                                   # Data layer implementation
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/{featureName}/data/
│       ├── {FeatureName}RepositoryImpl.kt  # Repository implementation
│       └── local/
│           ├── {FeatureName}Database.kt    # Room database
│           ├── {FeatureName}Dao.kt         # Data access object
│           └── {ModelName}Entity.kt        # Entity with mappers
│
└── feature/
    ├── {screen1-name}/                     # kebab-case folder name
    │   ├── build.gradle.kts
    │   └── src/main/kotlin/com/buildkt/{featureName}/feature/{screen1name}/
    │       ├── {Screen1Name}Pane.kt
    │       ├── {Screen1Name}UiState.kt
    │       ├── {Screen1Name}Intent.kt
    │       ├── {Screen1Name}Reducer.kt
    │       └── SideEffects.kt
    │
    └── {screen2-name}/
        └── ...
```

### Package Naming Convention

| Module | Namespace / Package |
|--------|---------------------|
| domain | `com.buildkt.{featureName}.domain` |
| domain/repository | `com.buildkt.{featureName}.domain.repository` |
| data | `com.buildkt.{featureName}.data` |
| data/local | `com.buildkt.{featureName}.data.local` |
| app | `com.buildkt.{featureName}.app` |
| app/di | `com.buildkt.{featureName}.app.di` |
| feature/{screen-name} | `com.buildkt.{featureName}.feature.{screenname}` |

**Note:** `{screenname}` is a single lowercase word (e.g., `habitlist`, `addhabit`, `analytics`).

### Navigation Routes

Use sealed interfaces for type-safe navigation routes:

```kotlin
sealed interface FeatureRoutes {
    val route: String

    companion object : FeatureRoutes {
        override val route = "feature"
    }

    data object List : FeatureRoutes {
        override val route = "feature/list"
    }

    data object Detail : FeatureRoutes {
        override val route = "feature/detail?id={id}"

        operator fun invoke(id: String) = route.replace("{id}", id)
    }
}
```

This pattern provides:
- **Type safety:** Compile-time verification of route existence
- **IDE autocompletion:** Easy discovery of available routes
- **Centralized routes:** All routes for a feature in one place
- **Parameter handling:** Type-safe route arguments via `invoke` operator

**Usage in Navigation:**

```kotlin
fun NavGraphBuilder.featureFlowNavigation(
    navController: NavController,
    route: String,
) = navigation(
    route = route,
    startDestination = FeatureRoutes.List.route,
) {
    listPane(navController, route = FeatureRoutes.List.route) {
        reducer = ListReducer
        sideEffects {
            itemClicked = navigateToRoute { _, intent ->
                FeatureRoutes.Detail(id = intent.itemId)
            }
        }
    }

    detailPane(navController, route = FeatureRoutes.Detail.route) {
        reducer = DetailReducer
    }
}
```

**External Usage:**

```kotlin
// In app module
featureFlowNavigation(
    navController = navController,
    route = FeatureRoutes.route,  // Use companion object for flow route
)
```

---

## File Templates

### Domain Layer

#### Domain Model
```kotlin
package com.buildkt.{featureName}.domain

data class {ModelName}(
    val id: String,
    val name: String,
    // Add fields as needed
)
```

#### Repository Interface
```kotlin
package com.buildkt.{featureName}.domain.repository

import com.buildkt.{featureName}.domain.{ModelName}

interface {FeatureName}Repository {
    suspend fun getAll(): List<{ModelName}>
    suspend fun getById(id: String): {ModelName}?
    suspend fun create(model: {ModelName}): {ModelName}
    suspend fun update(model: {ModelName})
    suspend fun delete(id: String)
}
```

### Data Layer

#### Room Database
```kotlin
package com.buildkt.{featureName}.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [{ModelName}Entity::class],
    version = 1,
    exportSchema = false,
)
abstract class {FeatureName}Database : RoomDatabase() {
    abstract fun {featureName}Dao(): {FeatureName}Dao
}
```

#### DAO
```kotlin
package com.buildkt.{featureName}.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface {FeatureName}Dao {

    @Query("SELECT * FROM {table_name} ORDER BY name ASC")
    suspend fun getAll(): List<{ModelName}Entity>

    @Query("SELECT * FROM {table_name} WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): {ModelName}Entity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: {ModelName}Entity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<{ModelName}Entity>)

    @Update
    suspend fun update(entity: {ModelName}Entity)

    @Query("DELETE FROM {table_name} WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM {table_name}")
    suspend fun count(): Int
}
```

#### Entity with Bidirectional Mapping
```kotlin
package com.buildkt.{featureName}.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.{featureName}.domain.{ModelName}

@Entity(tableName = "{table_name}")
data class {ModelName}Entity(
    @PrimaryKey val id: String,
    val name: String,
    // Mirror domain fields
) {
    fun toDomain(): {ModelName} = {ModelName}(
        id = id,
        name = name,
    )
}

fun {ModelName}.toEntity(): {ModelName}Entity = {ModelName}Entity(
    id = id,
    name = name,
)
```

#### Repository Implementation
```kotlin
package com.buildkt.{featureName}.data

import com.buildkt.{featureName}.data.local.{FeatureName}Dao
import com.buildkt.{featureName}.data.local.toEntity
import com.buildkt.{featureName}.domain.{ModelName}
import com.buildkt.{featureName}.domain.repository.{FeatureName}Repository
import java.util.UUID

class {FeatureName}RepositoryImpl(
    private val dao: {FeatureName}Dao,
) : {FeatureName}Repository {

    override suspend fun getAll(): List<{ModelName}> =
        dao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): {ModelName}? =
        dao.getById(id)?.toDomain()

    override suspend fun create(model: {ModelName}): {ModelName} {
        val withId = model.copy(id = UUID.randomUUID().toString())
        dao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(model: {ModelName}) {
        dao.update(model.toEntity())
    }

    override suspend fun delete(id: String) {
        dao.deleteById(id)
    }
}
```

### Presentation Layer

#### UiState
```kotlin
package com.buildkt.{featureName}.feature.{screenname}

import androidx.compose.runtime.Immutable

@Immutable
data class {ScreenName}UiState(
    val isLoading: Boolean = true,
    val items: List<ItemUiModel> = emptyList(),
    val error: String? = null,
    // Form fields (if applicable)
    val fieldValue: String = "",
    val fieldError: String? = null,
) {
    // Derived properties for validation
    val isFormValid: Boolean get() = fieldValue.isNotBlank() && fieldError == null
}

// UI models if needed (map from domain in SideEffects)
data class ItemUiModel(
    val id: String,
    val displayName: String,
)
```

#### Intent
```kotlin
package com.buildkt.{featureName}.feature.{screenname}

sealed interface {ScreenName}Intent {
    // Lifecycle
    data object PaneLaunched : {ScreenName}Intent

    // Navigation
    data object BackClicked : {ScreenName}Intent

    // User input (triggers validation side effect)
    data class FieldChanged(val value: String) : {ScreenName}Intent

    // Validation result (from side effect)
    data class FieldValidationResult(val error: String?) : {ScreenName}Intent

    // Async action
    data object SubmitClicked : {ScreenName}Intent

    // Async results
    sealed interface LoadResult : {ScreenName}Intent {
        data class Success(val items: List<ItemUiModel>) : LoadResult
        data class Failure(val message: String) : LoadResult
    }

    sealed interface SubmitResult : {ScreenName}Intent {
        data object Success : SubmitResult

        data class Failure(val message: String) : SubmitResult
    }
}
```

#### Reducer
```kotlin
package com.buildkt.{featureName}.feature.{screenname}

import com.buildkt.mvi.Reducer

val {ScreenName}Reducer: Reducer<{ScreenName}UiState, {ScreenName}Intent> =
    Reducer { state, intent ->
        when (intent) {
            {ScreenName}Intent.PaneLaunched -> state.copy(isLoading = true)
            {ScreenName}Intent.BackClicked -> state

            is {ScreenName}Intent.FieldChanged -> state.copy(
                fieldValue = intent.value,
                fieldError = null, // Clear error while typing
            )

            is {ScreenName}Intent.FieldValidationResult -> state.copy(
                fieldError = intent.error,
            )

            {ScreenName}Intent.SubmitClicked -> state.copy(isLoading = true)

            is {ScreenName}Intent.LoadResult.Success -> state.copy(
                isLoading = false,
                items = intent.items,
                error = null,
            )

            is {ScreenName}Intent.LoadResult.Failure -> state.copy(
                isLoading = false,
                error = intent.message,
            )

            {ScreenName}Intent.SubmitResult.Success -> state.copy(isLoading = false)

            is {ScreenName}Intent.SubmitResult.Failure -> state.copy(
                isLoading = false,
                error = intent.message,
            )
        }
    }
```

#### SideEffects
```kotlin
package com.buildkt.{featureName}.feature.{screenname}

import com.buildkt.{featureName}.domain.repository.{FeatureName}Repository
import com.buildkt.mvi.sideEffect

// Load data from repository
fun loadItems(repository: {FeatureName}Repository) =
    sideEffect<{ScreenName}UiState, {ScreenName}Intent> { _, _ ->
        try {
            val items = repository.getAll().map { domain ->
                ItemUiModel(
                    id = domain.id,
                    displayName = domain.name,
                )
            }
            {ScreenName}Intent.LoadResult.Success(items)
        } catch (e: Exception) {
            {ScreenName}Intent.LoadResult.Failure(
                e.message ?: "An error occurred while loading data."
            )
        }
    }

// Validation (business logic!)
val validateField = sideEffect<{ScreenName}UiState, {ScreenName}Intent> { state, _ ->
    val error = when {
        state.fieldValue.isBlank() -> "This field is required"
        state.fieldValue.length < 3 -> "Must be at least 3 characters"
        else -> null
    }
    {ScreenName}Intent.FieldValidationResult(error)
}

// Submit action
fun submitForm(repository: {FeatureName}Repository) =
    sideEffect<{ScreenName}UiState, {ScreenName}Intent> { state, _ ->
        try {
            repository.create(/* build domain model from state */)
            {ScreenName}Intent.SubmitResult.Success
        } catch (e: Exception) {
            {ScreenName}Intent.SubmitResult.Failure(
                "Failed to save. Please try again."
            )
        }
    }
```

#### Pane
```kotlin
package com.buildkt.{featureName}.feature.{screenname}

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.*
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@Composable
@MviScreen(
    uiState = {ScreenName}UiState::class,
    intent = {ScreenName}Intent::class,
)
fun {ScreenName}Pane(
    state: {ScreenName}UiState,
    onIntent: ({ScreenName}Intent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    LaunchedEffect(Unit) {
        onIntent({ScreenName}Intent.PaneLaunched)
    }

    ScreenScaffold(
        modifier = modifier,
        title = "{Screen Title}",
        isLoading = state.isLoading,
        onBackClicked = { onIntent({ScreenName}Intent.BackClicked) },
        snackbarHostState = snackbarHostState,
    ) {
        {ScreenName}Content(
            state = state,
            onIntent = onIntent,
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
        )
    }
}

@Composable
private fun {ScreenName}Content(
    state: {ScreenName}UiState,
    onIntent: ({ScreenName}Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
    ) {
        // UI implementation here
        // Use state properties for rendering
        // Call onIntent for user interactions
    }
}
```

### App Layer

#### Navigation
```kotlin
package com.buildkt.{featureName}.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.{featureName}.domain.repository.{FeatureName}Repository
import com.buildkt.{featureName}.feature.{screen1name}.*
import com.buildkt.{featureName}.feature.{screen2name}.*
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent

object {FeatureName}Routes {
    const val GRAPH = "{featureName}"
    const val SCREEN_1 = "{featureName}/screen1"
    const val SCREEN_2 = "{featureName}/screen2"
}

fun NavGraphBuilder.{featureName}Navigation(
    navController: NavController,
    repository: {FeatureName}Repository,
) = navigation(
    route = {FeatureName}Routes.GRAPH,
    startDestination = {FeatureName}Routes.SCREEN_1,
) {
    {screen1name}Pane(navController, route = {FeatureName}Routes.SCREEN_1) {
        reducer = {Screen1Name}Reducer

        sideEffects {
            paneLaunched = loadItems(repository)
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            // Map other intents to side effects
        }
    }

    {screen2name}Pane(navController, route = {FeatureName}Routes.SCREEN_2) {
        reducer = {Screen2Name}Reducer

        sideEffects {
            paneLaunched = loadData(repository)
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            submitClicked = submitForm(repository)
        }
    }
}
```

#### Hilt DI Module
```kotlin
package com.buildkt.{featureName}.app.di

import android.content.Context
import androidx.room.Room
import com.buildkt.{featureName}.data.{FeatureName}RepositoryImpl
import com.buildkt.{featureName}.data.local.{FeatureName}Dao
import com.buildkt.{featureName}.data.local.{FeatureName}Database
import com.buildkt.{featureName}.domain.repository.{FeatureName}Repository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): {FeatureName}Database =
        Room.databaseBuilder(
            context,
            {FeatureName}Database::class.java,
            "{featureName}.db"
        ).build()

    @Provides
    @Singleton
    fun provideDao(database: {FeatureName}Database): {FeatureName}Dao =
        database.{featureName}Dao()

    @Provides
    @Singleton
    fun provideRepository(dao: {FeatureName}Dao): {FeatureName}Repository =
        {FeatureName}RepositoryImpl(dao = dao)
}
```

---

## Standard Naming Conventions & Refactoring

To maintain consistency across features, follow these standard naming patterns for Intents and State properties.

### 1. Intent Naming Patterns

| Intent Category | Standard Name | Description |
|-----------------|---------------|-------------|
| **Lifecycle** | `Load{Entity}` (e.g., `LoadProduct`) | Triggered when the pane is launched to load data. |
| **Navigation** | `NavigateBack` | Triggered when the user clicks the back button. |
| **CRUD Actions** | `SaveChanges`, `Delete{Entity}` | Triggered when submitting a form or deleting an item. |
| **Field Changes**| `{FieldName}Changed` | Triggered when a user edits a form field. |
| **Validation** | `{FieldName}ValidationError` | Dispatched by side effects after validation. |
| **Async Results**| `{Action}Result.{Success/Failure}` | Results of async operations (e.g., `SaveChangesResult.Success`). |

### 2. State & Result Properties

- **Errors:** Use `Throwable?` for error properties (e.g., `saveError`, `loadError`). Avoid using `String?` for errors in the `UiState` to allow for better error handling/formatting in the UI.
- **Success Indicators:** Use `Boolean?` for one-time success states (e.g., `isSaved: Boolean? = null`).
- **Loading:** Use `isLoading: Boolean` to control progress indicators.

### 3. Refactoring Checklist

When refactoring an existing module to align with these patterns:

1. **Rename Intents:** Update `{ScreenName}Intent.kt` to use standard names (`NavigateBack`, `SaveChanges`, etc.).
2. **Update Reducer:** Update `{ScreenName}Reducer.kt` to handle the renamed intents and new state properties.
3. **Update SideEffects:**
   - Rename overridden properties in `{ScreenName}SideEffectsImpl`.
   - Update `sideEffect` implementations to return the new result intents.
   - Ensure `Failure` results pass a `Throwable`.
4. **Update Pane:**
   - Update `onIntent` calls in `{ScreenName}Pane.kt`.
   - Use `state.saveError?.message` (or a localized string mapper) for error display.
5. **Update Navigation:**
   - Update the `sideEffects` block in the navigation graph (e.g., `Navigation.kt`) to match the new intent names.

---

## Feature Specification Template

When generating a new feature, fill out this specification:

```markdown
## Feature: {FeatureName}

**Description:** {Brief description of the feature}

### Screens

#### Screen 1: {ScreenName}
- **Route:** `{featureName}/{screenname}`
- **Type:** List / Form / Detail / Settings
- **Description:** {What this screen does}
- **UI Elements:**
  - {Element 1}
  - {Element 2}
- **User Actions:**
  - {Action 1} → {What happens}
  - {Action 2} → {What happens}
- **Data:** {What data does it display/modify}

#### Screen 2: {ScreenName}
(repeat for each screen)

### Domain Models

```kotlin
data class {ModelName}(
    val id: String,
    val field1: Type,
    val field2: Type,
)
```

### Repository Methods

```kotlin
interface {FeatureName}Repository {
    suspend fun methodName(params): ReturnType
}
```

### Navigation Flow

Screen1 → (action) → Screen2 → (submit) → back to Screen1
```

---

## Extending for Backend Support

To add remote API support to an existing offline-first repository:

1. **Create RemoteDataSource interface** in `data/remote/`:
```kotlin
package com.buildkt.{featureName}.data.remote

interface {FeatureName}RemoteDataSource {
    suspend fun fetchAll(): List<{ModelName}Dto>
    suspend fun create(dto: {ModelName}Dto): {ModelName}Dto
}
```

2. **Create DTO with mappers:**
```kotlin
data class {ModelName}Dto(
    val id: String,
    val name: String,
) {
    fun toEntity(): {ModelName}Entity = {ModelName}Entity(id = id, name = name)
}
```

3. **Update Repository to sync:**
```kotlin
class {FeatureName}RepositoryImpl(
    private val dao: {FeatureName}Dao,
    private val remote: {FeatureName}RemoteDataSource? = null,
) : {FeatureName}Repository {

    override suspend fun getAll(): List<{ModelName}> {
        // Sync from remote if available
        remote?.let { source ->
            runCatching { source.fetchAll() }
                .onSuccess { dtos -> dao.insertAll(dtos.map { it.toEntity() }) }
        }
        // Always return from local (single source of truth)
        return dao.getAll().map { it.toDomain() }
    }
}
```

4. **Update DI Module** to inject RemoteDataSource when available.

---

## In-Memory Cache Pattern

For apps that need to cache data locally (e.g., offline-first, reduce API calls), implement the following pattern:

### Cache Model and Interface

```kotlin
package com.buildkt.{featureName}.data.cache

data class Cached{ModelName}(
    val id: String,
    val name: String,
    // Mirror domain fields with serializable types (e.g., String instead of LocalDateTime)
)

data class CacheEntry<T>(
    val data: T,
    val cachedAtMillis: Long = System.currentTimeMillis(),
) {
    fun isFresh(): Boolean = age() == CacheAge.FRESH

    fun age(): CacheAge {
        val ageMillis = System.currentTimeMillis() - cachedAtMillis
        return when {
            ageMillis < FRESH_DURATION_MILLIS -> CacheAge.FRESH
            ageMillis < STALE_DURATION_MILLIS -> CacheAge.STALE
            else -> CacheAge.EXPIRED
        }
    }

    companion object {
        private const val FRESH_DURATION_MILLIS = 5 * 60 * 1000L // 5 minutes
        private const val STALE_DURATION_MILLIS = 60 * 60 * 1000L // 1 hour
    }
}

enum class CacheAge { FRESH, STALE, EXPIRED }

interface {FeatureName}Cache {
    fun getList(): CacheEntry<List<Cached{ModelName}>>?
    fun cacheList(items: List<Cached{ModelName}>)
    fun getById(id: String): CacheEntry<Cached{ModelName}>?
    fun cacheItem(item: Cached{ModelName})
    fun observeList(): Flow<CacheEntry<List<Cached{ModelName}>>?>
    fun clear()
}
```

### In-Memory Cache Implementation

```kotlin
class InMemory{FeatureName}Cache : {FeatureName}Cache {

    private val listFlow = MutableStateFlow<CacheEntry<List<Cached{ModelName}>>?>(null)
    private val itemCache = mutableMapOf<String, CacheEntry<Cached{ModelName}>>()

    override fun getList(): CacheEntry<List<Cached{ModelName}>>? = listFlow.value

    override fun cacheList(items: List<Cached{ModelName}>) {
        val entry = CacheEntry(items)
        listFlow.value = entry
        items.forEach { itemCache[it.id] = CacheEntry(it, entry.cachedAtMillis) }
    }

    override fun getById(id: String): CacheEntry<Cached{ModelName}>? = itemCache[id]

    override fun cacheItem(item: Cached{ModelName}) {
        itemCache[item.id] = CacheEntry(item)
    }

    override fun observeList(): Flow<CacheEntry<List<Cached{ModelName}>>?> = listFlow

    override fun clear() {
        listFlow.value = null
        itemCache.clear()
    }
}
```

### Repository with Cache-First Strategy

```kotlin
class {FeatureName}RepositoryImpl(
    private val remoteDataSource: {FeatureName}RemoteDataSource,
    private val cache: {FeatureName}Cache,
) : {FeatureName}Repository {

    override suspend fun getAll(forceRefresh: Boolean): Result<List<{ModelName}>> {
        val cachedEntry = cache.getList()

        // Return fresh cache immediately
        if (!forceRefresh && cachedEntry != null && cachedEntry.isFresh()) {
            return Result.Success(
                data = cachedEntry.data.map { it.toDomain() },
                source = DataSource.CACHE_FRESH,
            )
        }

        // Try network, fallback to stale cache on error
        return when (val result = remoteDataSource.fetchAll()) {
            is RemoteResult.Success -> {
                cache.cacheList(result.data.map { it.toCached() })
                Result.Success(
                    data = result.data.map { it.toDomain() },
                    source = DataSource.NETWORK,
                )
            }
            is RemoteResult.Error -> {
                if (cachedEntry != null) {
                    val source = when (cachedEntry.age()) {
                        CacheAge.FRESH -> DataSource.CACHE_FRESH
                        CacheAge.STALE -> DataSource.CACHE_STALE
                        CacheAge.EXPIRED -> DataSource.CACHE_EXPIRED
                    }
                    Result.Success(
                        data = cachedEntry.data.map { it.toDomain() },
                        source = source,
                    )
                } else {
                    Result.Error(result.error)
                }
            }
        }
    }
}
```

---

## Mock Remote Data Source Pattern

For development and testing without a real backend, implement a mock data source:

### Remote Data Source Interface

```kotlin
package com.buildkt.{featureName}.data.remote

interface {FeatureName}RemoteDataSource {
    suspend fun fetchAll(): RemoteResult<List<{ModelName}Dto>>
    suspend fun fetchById(id: String): RemoteResult<{ModelName}Dto>
}

sealed class RemoteResult<out T> {
    data class Success<T>(val data: T) : RemoteResult<T>()
    data class Error(val error: {FeatureName}Error) : RemoteResult<Nothing>()
}
```

### Mock Implementation

```kotlin
class Mock{FeatureName}RemoteDataSource(
    private val errorProbability: Float = 0.15f,
    private val simulateNetworkDelay: Boolean = true,
) : {FeatureName}RemoteDataSource {

    override suspend fun fetchAll(): RemoteResult<List<{ModelName}Dto>> {
        simulateNetworkConditions()

        if (shouldSimulateError()) {
            return createRandomError()
        }

        return RemoteResult.Success(MockData.items)
    }

    override suspend fun fetchById(id: String): RemoteResult<{ModelName}Dto> {
        simulateNetworkConditions()

        if (shouldSimulateError()) {
            return createRandomError()
        }

        val item = MockData.items.find { it.id == id }
        return if (item != null) {
            RemoteResult.Success(item)
        } else {
            RemoteResult.Error(
                {FeatureName}Error.RemoteError(
                    errorCode = "NOT_FOUND",
                    errorTitle = "Not Found",
                    message = "Item with ID '$id' could not be found.",
                )
            )
        }
    }

    private suspend fun simulateNetworkConditions() {
        if (simulateNetworkDelay) {
            delay(Random.nextLong(300, 1200))
        }
    }

    private fun shouldSimulateError(): Boolean = Random.nextFloat() < errorProbability

    private fun <T> createRandomError(): RemoteResult.Error {
        val error = when (Random.nextInt(4)) {
            0 -> {FeatureName}Error.NetworkError({FeatureName}Error.NetworkError.Type.SERVER_ERROR)
            1 -> {FeatureName}Error.NetworkError({FeatureName}Error.NetworkError.Type.TIMEOUT)
            2 -> {FeatureName}Error.NetworkError({FeatureName}Error.NetworkError.Type.SERVER_ERROR)
            else -> {FeatureName}Error.RemoteError(
                errorCode = "RATE_LIMIT_EXCEEDED",
                errorTitle = "Too Many Requests",
                message = "Please wait a moment before trying again.",
            )
        }
        return RemoteResult.Error(error)
    }
}

private object MockData {
    val items = listOf(
        {ModelName}Dto(
            id = "1",
            name = "Sample Item 1",
            // ... other fields with realistic sample data
        ),
        {ModelName}Dto(
            id = "2",
            name = "Sample Item 2",
            // ... other fields
        ),
        // Add 4-6 sample items with varied data
    )
}
```

### DI Module with Mock Data Source

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideCache(): {FeatureName}Cache = InMemory{FeatureName}Cache()

    @Provides
    @Singleton
    fun provideRemoteDataSource(): {FeatureName}RemoteDataSource =
        Mock{FeatureName}RemoteDataSource(
            errorProbability = 0.15f,
            simulateNetworkDelay = true,
        )

    @Provides
    @Singleton
    fun provideRepository(
        remoteDataSource: {FeatureName}RemoteDataSource,
        cache: {FeatureName}Cache,
    ): {FeatureName}Repository = {FeatureName}RepositoryImpl(
        remoteDataSource = remoteDataSource,
        cache = cache,
    )
}
```

---

## Reference Implementation

For complete examples of this architecture, see:
- `@samples/habit` - Canonical multi-module offline-first habit tracker
- `@samples/railguide` - Article help system with cache-first data loading and mock API
- `@samples/pricetrack` - Multi-feature offline-first app using Room (6 features)
- `@samples/electronics` - E-commerce app with complex navigation and multiple features
- `@samples/supermarket` - Grocery shopping app with cart and orders flow
- `@samples/restaurants` - Feature module with Paging 3 and API simulation

---

## Validation Checklist

Before completing feature generation, verify:

- [ ] All packages follow `com.buildkt.{featureName}.*` convention
- [ ] Domain layer has no Android dependencies (pure Kotlin)
- [ ] Repository interface is in domain, implementation in data
- [ ] Room Database, DAO, and Entity are in `data/local/`
- [ ] Repository implementation follows cache-first strategy if remote data is used
- [ ] Mock Remote Data Source is implemented for testing and simulation if no real backend is available
- [ ] Entity has bidirectional mapping (`toDomain()` and `toEntity()`)
- [ ] Each screen has all 5 MVI files (Pane, UiState, Intent, Reducer, SideEffects)
- [ ] Business logic is in SideEffects, NOT in Pane
- [ ] Validation is in SideEffects or UiState derived properties
- [ ] Navigation wires all screens in app module
- [ ] Hilt module provides Database, DAO, and Repository
- [ ] All modules added to settings.gradle.kts
