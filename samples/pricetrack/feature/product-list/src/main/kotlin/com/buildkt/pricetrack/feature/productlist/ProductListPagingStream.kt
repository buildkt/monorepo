package com.buildkt.pricetrack.feature.productlist

import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.buildkt.mvi.StateStream
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/**
 * The paged product list, kept out of [ProductListUiState]. Room invalidates the pager when products change (a restored
 * product, a sync), so nothing has to reload it.
 */
class ProductListPagingStream @Inject constructor(private val repository: ProductRepository) :
    StateStream<ProductListUiState, PagingData<ProductUiState>> {

    override fun open(state: StateFlow<ProductListUiState>, scope: CoroutineScope): Flow<PagingData<ProductUiState>> =
        repository
            .getPagedAll()
            .map { page -> page.map { product -> ProductUiState(product) } }
            .cachedIn(scope)
}
