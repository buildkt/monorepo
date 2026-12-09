package com.buildkt.mvi

import kotlin.reflect.KClass

/**
 * Feeds a `Flow` parameter of an `@MviScreen` Pane from a `StateStream`, so a stream such as a paged list stays out of
 * the reduced `UiState` and `Intent`.
 *
 * [stream] must implement `StateStream<UiState, T>` for the Pane's `Flow<T>` parameter and have an `@Inject`
 * constructor: the generated navigation code gets it from Hilt and opens it once per ViewModel.
 *
 * ### Example:
 * ```kotlin
 * class ProductListPagingStream @Inject constructor(
 *     private val repository: ProductRepository,
 * ) : StateStream<ProductListUiState, PagingData<ProductUiState>> {
 *     override fun open(state: StateFlow<ProductListUiState>, scope: CoroutineScope) =
 *         repository.getPagedAll().map { page -> page.map(::ProductUiState) }.cachedIn(scope)
 * }
 *
 * @MviScreen(uiState = ProductListUiState::class, intent = ProductListIntent::class)
 * @Composable
 * fun ProductListPane(
 *     state: ProductListUiState,
 *     onIntent: (ProductListIntent) -> Unit,
 *     @MviStream(ProductListPagingStream::class) products: Flow<PagingData<ProductUiState>>,
 * ) {
 *     val pagingItems = products.collectAsLazyPagingItems()
 *     // …
 * }
 * ```
 */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.SOURCE)
annotation class MviStream(val stream: KClass<*>)
