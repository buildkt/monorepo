package com.fabrik.feature.product.presentation.list

import androidx.paging.PagingData
import com.fabrik.feature.product.domain.Product
import com.fabrik.mvi.WithSideEffect
import kotlinx.coroutines.flow.Flow

sealed interface ProductListIntent {
    @WithSideEffect
    data object PaneLaunched : ProductListIntent

    data class ProductsLoaded(
        val products: Flow<PagingData<Product>>,
    ) : ProductListIntent

    @WithSideEffect
    data class ProductClicked(
        val productId: Long,
    ) : ProductListIntent

    @WithSideEffect
    data object AddProductClicked : ProductListIntent
}
