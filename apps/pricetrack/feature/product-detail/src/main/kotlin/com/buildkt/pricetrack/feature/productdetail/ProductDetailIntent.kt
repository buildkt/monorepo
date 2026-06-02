package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import com.buildkt.mvi.TriggersSideEffect

sealed interface ProductDetailIntent {
    @TriggersSideEffect
    data class PaneLaunched(val productId: String) : ProductDetailIntent

    @TriggersSideEffect
    data object BackClicked : ProductDetailIntent

    @TriggersSideEffect
    data object EditProductClicked : ProductDetailIntent

    @TriggersSideEffect
    data object AddPriceClicked : ProductDetailIntent

    @TriggersSideEffect
    data class EditPriceClicked(val priceId: String) : ProductDetailIntent

    @TriggersSideEffect
    data class DeletePriceClicked(val priceId: String) : ProductDetailIntent

    sealed interface LoadDetailResult : ProductDetailIntent {
        @TriggersSideEffect
        data class Success(
            val product: Product,
            val prices: List<PriceWithSupermarket>,
        ) : LoadDetailResult

        @TriggersSideEffect
        data class Failure(val message: String) : LoadDetailResult
    }

    sealed interface DeletePriceResult : ProductDetailIntent {
        @TriggersSideEffect
        data object Success : DeletePriceResult
        @TriggersSideEffect
        data class Failure(val message: String) : DeletePriceResult
    }
}
