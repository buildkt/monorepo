package com.buildkt.feature.product.presentation.detail

import com.buildkt.feature.product.domain.Product
import com.buildkt.mvi.WithSideEffect

sealed interface ProductDetailIntent {
    @WithSideEffect
    data class PaneLaunched(
        val productId: Long,
    ) : ProductDetailIntent

    data class LoadSuccess(
        val product: Product,
    ) : ProductDetailIntent

    data class LoadFailure(
        val message: String,
    ) : ProductDetailIntent

    @WithSideEffect
    data object BackClicked : ProductDetailIntent

    @WithSideEffect
    data class EditClicked(
        val productId: Long,
    ) : ProductDetailIntent

    @WithSideEffect
    data class DeleteClicked(
        val productId: Long,
    ) : ProductDetailIntent

    data object DeleteSuccess : ProductDetailIntent

    data class DeleteFailure(
        val message: String,
    ) : ProductDetailIntent
}
