# High-Performance Search and Filter for Product List

Implement high-performance search and filtering in the `product-list` feature using Room FTS4/5 for local search and Supabase (PostgREST) for remote search.

## Proposed Changes

### Domain Layer

#### [MODIFY] [ProductRepository.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/repository/ProductRepository.kt)
- Update `getPagedAll` to accept a nullable `query` string.

---

### Data Layer

#### [NEW] [ProductFtsEntity.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/local/ProductFtsEntity.kt)
- Create an FTS entity mapping to `ProductEntity` for full-text search.

#### [MODIFY] [ProductDao.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/local/ProductDao.kt)
- Add `searchPagedAllWithMinPrice(query: String)` using FTS `MATCH` operator.

#### [MODIFY] [PriceTrackDatabase.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/local/PriceTrackDatabase.kt)
- Add `ProductFtsEntity` to the list of entities.

#### [MODIFY] [ProductRemoteDataSource.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/remote/ProductRemoteDataSource.kt)
- Update `getProducts` to accept a nullable `query` string.
- Implement Supabase search using `.ilike()` or similar for the `name` and `brand` fields.

#### [MODIFY] [ProductRemoteMediator.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/remote/ProductRemoteMediator.kt)
- Accept `query` in constructor.
- Pass `query` to `remoteDataSource.getProducts`.
- In `loadType == LoadType.REFRESH`, clear data only if it matches the current query context or if pagination logic requires it.

#### [MODIFY] [ProductRepositoryImpl.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/ProductRepositoryImpl.kt)
- Update `getPagedAll(query: String?)` implementation.
- If `query` is present, use `searchPagedAllWithMinPrice`.
- Instantiate `ProductRemoteMediator` with the `query`.

---

### Presentation Layer (MVI)

#### [MODIFY] [ProductListUiState.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/product-list/src/main/kotlin/com/buildkt/pricetrack/feature/productlist/ProductListUiState.kt)
- Add `searchQuery: String = ""` to `ProductListUiState`.

#### [MODIFY] [ProductListIntent.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/product-list/src/main/kotlin/com/buildkt/pricetrack/feature/productlist/ProductListIntent.kt)
- Add `UpdateSearchQuery(query: String)` intent.
- Update `LoadProductList` to optionally take a query, or rely on state.

#### [MODIFY] [ProductListReducer.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/product-list/src/main/kotlin/com/buildkt/pricetrack/feature/productlist/ProductListReducer.kt)
- Handle `UpdateSearchQuery` to update the state.

#### [MODIFY] [ProductListSideEffects.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/product-list/src/main/kotlin/com/buildkt/pricetrack/feature/productlist/ProductListSideEffects.kt)
- Handle `UpdateSearchQuery`: use `debounce(300ms)` and trigger `LoadProductList`.

---

### UI Layer

#### [MODIFY] [ProductListPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/product-list/src/main/kotlin/com/buildkt/pricetrack/feature/productlist/ProductListPane.kt)
- Add a Search Bar using `TextField` with expressive styling at the top of the list.

## Verification Plan

### Automated Tests
- Add unit tests for `ProductDao` search query (if Robolectric is available).
- Update `ProductListReducerTest` to verify state updates for search query.
- Update `ProductListSideEffectsTest` to verify debounced search triggering.

### Manual Verification
- Deploy the app and test search with various queries.
- Verify that search works offline (Room FTS).
- Verify that search works online (Supabase integration).
