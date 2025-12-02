package com.buildkt.feature.product.presentation.detail

import com.buildkt.feature.product.domain.Product
import com.buildkt.mvi.TriggersSideEffect

sealed interface ProductDetailIntent {
    @TriggersSideEffect
    data class PaneLaunched(
        val productId: Long,
    ) : ProductDetailIntent

    data class LoadSuccess(
        val product: Product,
    ) : ProductDetailIntent

    data class LoadFailure(
        val message: String,
    ) : ProductDetailIntent

    @TriggersSideEffect
    data object BackClicked : ProductDetailIntent

    @TriggersSideEffect
    data class EditClicked(
        val productId: Long,
    ) : ProductDetailIntent

    @TriggersSideEffect
    data class DeleteClicked(
        val productId: Long,
    ) : ProductDetailIntent

    data object DeleteSuccess : ProductDetailIntent

    data class DeleteFailure(
        val message: String,
    ) : ProductDetailIntent
}
