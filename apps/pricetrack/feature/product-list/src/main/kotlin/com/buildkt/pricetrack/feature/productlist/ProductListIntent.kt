package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.TriggersSideEffect

sealed interface ProductListIntent {
    @TriggersSideEffect
    data object PaneLaunched : ProductListIntent

    @TriggersSideEffect
    data object RefreshRequested : ProductListIntent

    @TriggersSideEffect
    data object AddProductClicked : ProductListIntent

    @TriggersSideEffect
    data class ProductClicked(val productId: String) : ProductListIntent

    @TriggersSideEffect
    data object SupermarketsClicked : ProductListIntent

    @TriggersSideEffect
    data class DeleteProductClicked(val productId: String) : ProductListIntent

    sealed interface LoadProductsResult : ProductListIntent {
        @TriggersSideEffect
        data class Success(val products: List<com.buildkt.pricetrack.domain.Product>) : LoadProductsResult
        @TriggersSideEffect
        data class Failure(val message: String) : LoadProductsResult
    }

    sealed interface DeleteProductResult : ProductListIntent {
        @TriggersSideEffect
        data object Success : DeleteProductResult
        @TriggersSideEffect
        data class Failure(val message: String) : DeleteProductResult
    }
}
