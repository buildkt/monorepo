package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
sealed interface ProductDetailIntent {
    data class PaneLaunched(val productId: String) : ProductDetailIntent

    data object BackClicked : ProductDetailIntent

    data object EditProductClicked : ProductDetailIntent

    data object AddPriceClicked : ProductDetailIntent
    data class EditPriceClicked(val priceId: String) : ProductDetailIntent
    data class DeletePriceClicked(val priceId: String) : ProductDetailIntent

    data object DeleteProductClicked : ProductDetailIntent

    sealed interface LoadDetailResult : ProductDetailIntent {
        data class Success(val product: Product, val prices: List<PriceWithSupermarket>) : LoadDetailResult
        data class Failure(val message: String) : LoadDetailResult
    }

    sealed interface DeletePriceResult : ProductDetailIntent {
        data object Success : DeletePriceResult
        data class Failure(val message: String) : DeletePriceResult
    }

    sealed interface DeleteProductResult : ProductDetailIntent {
        data object Success : DeleteProductResult
        data class Failure(val message: String) : DeleteProductResult
    }
}
