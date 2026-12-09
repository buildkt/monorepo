package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.buildkt.mvi.StateStream
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest

/** How long the query and brand must stay unchanged before they're searched. */
internal val SEARCH_DEBOUNCE = 300.milliseconds

/**
 * The paged search results, kept out of [ProductSearchUiState] and derived from its query and selected brand.
 *
 * A new query or brand cancels the search before it. Until it has stayed unchanged for [SEARCH_DEBOUNCE], the
 * results are an empty page that's still loading, so the screen shows progress instead of "no results". With neither a
 * query nor a brand, they're an empty page.
 */
class ProductSearchPagingStream @Inject constructor(private val repository: ProductRepository) :
    StateStream<ProductSearchUiState, PagingData<ProductUiState>> {

    @OptIn(ExperimentalCoroutinesApi::class) // transformLatest
    override fun open(
        state: StateFlow<ProductSearchUiState>,
        scope: CoroutineScope,
    ): Flow<PagingData<ProductUiState>> = state
        .map { SearchKey(query = it.query, brand = it.selectedBrand) }
        .distinctUntilChanged()
        .transformLatest { key ->
            if (key.isEmpty) {
                emit(PagingData.empty())
                return@transformLatest
            }
            emit(PagingData.empty(sourceLoadStates = loadStates(refresh = LoadState.Loading)))
            delay(SEARCH_DEBOUNCE)
            try {
                emitAll(repository.getPagedAll(query = key.query, brand = key.brand).map(::toUiState))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emit(PagingData.empty(sourceLoadStates = loadStates(refresh = LoadState.Error(e))))
            }
        }.cachedIn(scope)

    private fun toUiState(page: PagingData<Product>) = page.map { product -> ProductUiState(product) }

    private fun loadStates(refresh: LoadState) = LoadStates(
        refresh = refresh,
        prepend = LoadState.NotLoading(endOfPaginationReached = false),
        append = LoadState.NotLoading(endOfPaginationReached = false),
    )

    private data class SearchKey(val query: String, val brand: String?) {
        val isEmpty get() = query.isBlank() && brand == null
    }
}
