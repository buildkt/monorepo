# Architectural Proposal: Hilt Integration for BuildKt MVI

## 1. Problem Statement
The current MVI framework implementation relies on a "UI-side configuration" pattern. Dependencies (Repositories, Use Cases) are instantiated at the top-level (e.g., `MainActivity`), passed down through navigation functions, and finally "captured" into side-effect lambdas within the `NavGraphBuilder`.

### Current Flow:
1. **Activity**: Creates `ProductRepository` via `remember`.
2. **Navigation Graph**: Receives `ProductRepository` as a parameter.
3. **MVI Pane Extension**: Receives `ProductRepository` and passes it to a `SideEffectMap` builder.
4. **ViewModel Factory**: Receives the manually constructed `SideEffectMap` and instantiates the ViewModel.

### Issues:
- **Violation of DI Principles**: The UI layer (Navigation/Activity) shouldn't manage the lifecycle or instantiation of data-layer dependencies.
- **Boilerplate**: Navigation functions must carry every repository used by any screen in their flow, leading to "prop-drilling" at the architectural level.
- **Testing**: Difficult to mock dependencies for a single screen without mocking the entire navigation flow or the manual factory.

## 2. Root Cause
The `MviScaffoldingProcessor` currently generates a concrete `SideEffectMap` class that acts as a simple data holder for lambdas provided in the Navigation DSL. Because this class is instantiated in the `NavGraphBuilder`, its dependencies must be available at that site.

## 3. Proposed Solution: Hilt-Injectable SideEffect Maps

Instead of treating the `SideEffectMap` as a passive container configured in the UI, we should treat it as a **first-class business logic component** that can be managed by Hilt.

### Step 1: Interface-Based Generation
The KSP processor will be updated to generate a **SideEffectMap interface** for each screen, instead of just a concrete class.

**Generated Interface (Example):**
```kotlin
interface ProductListSideEffectMap : SideEffectMap<ProductListState, ProductListIntent> {
    val onLaunched: SideEffect<ProductListState, ProductListIntent>? get() = null
    val onProductClicked: SideEffect<ProductListState, ProductListIntent>? get() = null
}
```

### Step 2: Hilt-Injected Implementation
Developers can now create a dedicated class for business logic that implements this generated interface and uses Hilt's `@Inject`.

**Developer Code:**
```kotlin
@MviSideEffects(pane = ProductListPane::class)
class ProductListBusinessLogic @Inject constructor(
    private val repository: ProductRepository
) : ProductListSideEffectMap {

    override val onLaunched = sideEffect {
        val products = repository.getProducts()
        newIntent(ProductListIntent.OnProductsLoaded(products))
    }
}
```

### Step 3: Standardized Hilt ViewModel Generation

The `@MviScreen` annotation on the Composable function remains the **primary trigger** for generating the screen's boilerplate (ViewModel, Navigation, etc.). The processor will now exclusively generate Hilt-compatible ViewModels:

- For every `@MviScreen`, the processor generates a `@HiltViewModel`.
- The ViewModel has an `@Inject constructor` that takes the generated `SideEffectMap` interface as a parameter.
- This mandates that every screen must have a corresponding implementation of the `SideEffectMap` interface annotated with `@MviSideEffects`.

**Generated Hilt ViewModel Example:**
```kotlin
@HiltViewModel
class ProductListViewModel @Inject constructor(
    sideEffects: ProductListSideEffectMap, // Injected by Hilt
    // ... other params (State, Reducer if also injected)
) : ViewModel(..., sideEffects)
```

### Step 4: Clean Navigation
The generated `NavGraphBuilder` extension is simplified. It no longer accepts a `sideEffects { ... }` block or repository parameters. It exclusively uses `hiltViewModel()` to resolve the ViewModel and its dependencies.

**New Navigation Code:**
```kotlin
// No repository parameters or side-effect configuration!
productListPane(navController, route = "products") {
    // Only UI configuration here (e.g. Reducer or Nav Args)
    reducer = ProductListReducer()
}
```

### Step 5: Automated Hilt Module Generation (Optional but Recommended)
To eliminate the need for developers to manually write `@Binds` methods, the processor can automatically generate a Hilt Module for each screen.

**Generated Module:**
```kotlin
@Module
@InstallIn(ViewModelComponent::class)
abstract class ProductListMviModule {
    @Binds
    abstract fun bindSideEffectMap(
        impl: ProductListBusinessLogic
    ): ProductListSideEffectMap
}
```

## 4. Why this approach?
- **Leverages Existing Abstractions**: It builds upon the `SideEffectMap` concept already present in the library.
- **Decouples UI from Logic**: The Navigation graph only knows about routes and UI state, while Hilt handles the business logic wiring.
- **Type Safety**: The generated interface ensures that the developer implements side effects for the correct intents.
- **Testability**: You can now unit test `ProductListBusinessLogic` in isolation by just mocking the repository, without involving Compose or Navigation.

## 5. Implementation Roadmap
1. **library:mvi:annotation**: Add `@MviSideEffects(pane: KClass<*>)`.
2. **library:mvi:annotation-processor**:
   - Update `generateSideEffectMapClass` to output an interface.
   - Update `generateViewModel` to exclusively support `@HiltViewModel` and constructor injection of the map.
   - Update `generateNavigationForPane` to use `hiltViewModel()` and remove the legacy `sideEffects` DSL and manual factory logic.
   - Implement `generateMviHiltModule` to automate implementation binding.
3. **Migration**:
   - Move all business logic from existing `NavGraphBuilder` extensions into new classes annotated with `@MviSideEffects`.
   - Remove all repository parameters from navigation functions across all samples.
   - Remove manual repository instantiation in `MainActivity`.
