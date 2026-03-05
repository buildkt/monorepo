package com.buildkt.supermarket.feature.products

import com.buildkt.mvi.TriggersSideEffect
import com.buildkt.supermarket.domain.ProductCategory

sealed interface ProductsIntent {

    @TriggersSideEffect
    data object PaneLaunched : ProductsIntent

    @TriggersSideEffect
    data class SearchQueryChanged(val query: String) : ProductsIntent

    @TriggersSideEffect
    data class CategorySelected(val category: ProductCategory?) : ProductsIntent

    @TriggersSideEffect
    data class ProductClicked(val productId: String) : ProductsIntent

    data object DismissProductDetail : ProductsIntent

    data class QuantityChanged(val quantity: Int) : ProductsIntent

    @TriggersSideEffect
    data object AddToCartClicked : ProductsIntent

    @TriggersSideEffect
    data object CartClicked : ProductsIntent

    data class CartCountUpdated(val count: Int) : ProductsIntent

    sealed interface LoadResult : ProductsIntent {
        data class Success(
            val products: List<ProductListItem>,
            val categories: List<CategoryChip>,
        ) : LoadResult

        data class Failure(val message: String) : LoadResult
    }

    sealed interface ProductDetailResult : ProductsIntent {
        data class Success(val product: ProductDetail) : ProductDetailResult
        data class Failure(val message: String) : ProductDetailResult
    }

    sealed interface AddToCartResult : ProductsIntent {
        @TriggersSideEffect
        data object Success : AddToCartResult

        data class Failure(val message: String) : AddToCartResult
    }
}
