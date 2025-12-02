package com.buildkt.feature.product.presentation.list

import androidx.paging.PagingData
import com.buildkt.feature.product.domain.Product
import com.buildkt.mvi.WithSideEffect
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
