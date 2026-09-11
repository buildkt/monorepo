package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product

sealed interface ProductDetailIntent {

    data object AddPrice : ProductDetailIntent

    data object DeleteProduct : ProductDetailIntent

    sealed interface DeleteProductResult : ProductDetailIntent {
        data class Success(val productId: String) : DeleteProductResult
        data class Failure(val error: AppError) : DeleteProductResult
    }

    data object DismissSupermarketSheet : ProductDetailIntent

    data class EditPrice(val priceId: String) : ProductDetailIntent

    data object EditProduct : ProductDetailIntent

    data class LoadProduct(val productId: String) : ProductDetailIntent

    sealed interface LoadProductResult : ProductDetailIntent {
        data class Success(val product: Product, val prices: List<PriceWithSupermarket>) : LoadProductResult
        data class Failure(val error: AppError) : LoadProductResult
    }

    data object NavigateBack : ProductDetailIntent

    data class SelectSupermarket(val supermarketName: String, val supermarketLogoUri: String?) : ProductDetailIntent
}
