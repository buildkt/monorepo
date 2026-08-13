package com.buildkt.feature.product.presentation.detail

import com.buildkt.feature.product.domain.Product
sealed interface ProductDetailIntent {
    data class PaneLaunched(val productId: Long,) : ProductDetailIntent

    data class LoadSuccess(val product: Product,) : ProductDetailIntent

    data class LoadFailure(val message: String,) : ProductDetailIntent
    data object BackClicked : ProductDetailIntent
    data class EditClicked(val productId: Long,) : ProductDetailIntent
    data class DeleteClicked(val productId: Long,) : ProductDetailIntent

    data object DeleteSuccess : ProductDetailIntent

    data class DeleteFailure(val message: String,) : ProductDetailIntent

    data class ShowMessage(val message: String) : ProductDetailIntent
    data object DismissSnackbar : ProductDetailIntent
}
