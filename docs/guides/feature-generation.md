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
   - After writing to Room, call `syncScheduler.requestSync()` to trigger background synchronization.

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
- **Ownership Rule**: The reducer belongs to the feature. Annotate it with `@MviReducer` and the generated
  navigation function uses it by default, so the composition module never assigns `reducer`:

```kotlin
@MviReducer
val ProductListReducer: Reducer<ProductListUiState, ProductListIntent> = Reducer { state, intent ->
    when (intent) { /* … */ }
}
```

### Step 5: Wire Navigation
In the `composition` module (or feature composition root), use the generated DSL to wire everything together.
Each `@MviScreen` also generates a type-safe route, `<Screen>Route`, from the Pane's `@NavArgument` parameters
(a `data object` when there are none, a `data class` otherwise; nullable arguments default to `null`). Navigate with
those route objects, never strings: a missing or mistyped argument then doesn't compile.

```kotlin
navigation<MyAppGraph>(startDestination = ProductListRoute) {
    productListPane(navController) {
        // No `reducer = …`: the feature's @MviReducer is the default
        sideEffects {
            paneLaunched = loadProducts(repository)
            itemClicked = navigateToRoute { _, intent -> ProductDetailRoute(productId = intent.id) }
        }
    }
}
```

A screen that adds and edits (a form) is a single destination. Give the Pane an optional argument, such as
`@NavArgument productId: String? = null`, and navigate with `ProductFormRoute(productId = null)` to add.

### Paged lists: a stream next to the state, never inside it
**Never put a `Flow<PagingData<…>>` in a `UiState` or an `Intent`.** The state stops being plain data: two states never
compare equal, time travel can't restore one, and re-mapping the flow in the reducer restarts the pager on every
intent. Instead, the paged list is a `StateStream` that the ViewModel opens once and keeps beside the state:

1. **Write the stream** in the feature module: an `@Inject` class implementing `StateStream<UiState, PagingData<T>>`.
   It maps domain items to UI items and caches in the scope it's given. A list that depends on the state (a search
   query, a filter) derives from the `state` flow: `transformLatest` cancels the stale search, and a debounce belongs
   here rather than in the Pane.
   ```kotlin
   class ProductListPagingStream @Inject constructor(
       private val repository: ProductRepository,
   ) : StateStream<ProductListUiState, PagingData<ProductUiState>> {
       override fun open(state: StateFlow<ProductListUiState>, scope: CoroutineScope) =
           repository.getPagedAll().map { page -> page.map(::ProductUiState) }.cachedIn(scope)
   }
   ```
2. **Take it in the Pane** as an `@MviStream` parameter. The generated navigation code gets the stream from Hilt
   and opens it through the ViewModel; the composition module wires nothing.
   ```kotlin
   fun ProductListPane(
       state: ProductListUiState,
       onIntent: (ProductListIntent) -> Unit,
       @MviStream(ProductListPagingStream::class) products: Flow<PagingData<ProductUiState>>,
   ) {
       val pagingItems = products.collectAsLazyPagingItems()
       val isLoading = pagingItems.loadState.refresh is LoadState.Loading && pagingItems.itemCount == 0
       // …
   }
   ```
3. **Leave loading out of the state.** Loading, empty and error come from `pagingItems.loadState`, so there are no
   `LoadX`/`LoadXResult` intents and no `isLoading` flag for the list. Room invalidates the pager when the data
   changes (a restore, a sync), so nothing reloads it by hand.
4. **Test the stream** with `androidx.paging:paging-testing`: open it on a `MutableStateFlow` of the state with the
   test's `backgroundScope`, and read pages with `asSnapshot()`. See `ProductListPagingStreamTest` and
   `ProductSearchPagingStreamTest` (debounce, empty query, failed search) in `samples/pricetrack`.
   Don't call `asSnapshot()` on the opened flow itself: `cachedIn` shares it, it never completes, and the test hangs.
   Take one emission and snapshot that:
   `flowOf(stream.open(state, backgroundScope).first()).asSnapshot()`.
