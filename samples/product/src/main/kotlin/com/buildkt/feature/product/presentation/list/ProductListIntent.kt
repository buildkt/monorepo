package com.buildkt.feature.product.presentation.list

import androidx.paging.PagingData
import com.buildkt.feature.product.domain.Product
import kotlinx.coroutines.flow.Flow

sealed interface ProductListIntent {
    data object PaneLaunched : ProductListIntent

    data class ProductsLoaded(val products: Flow<PagingData<Product>>,) : ProductListIntent
    data class ProductClicked(val productId: Long,) : ProductListIntent
    data object AddProductClicked : ProductListIntent
}
