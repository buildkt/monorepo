package com.buildkt.feature.product.presentation.detail

import com.buildkt.mvi.Reducer

class ProductDetailReducer : Reducer<ProductDetailUiState, ProductDetailIntent>() {
    override fun ProductDetailUiState.reduce(intent: ProductDetailIntent): ProductDetailUiState =
        when (intent) {
            is ProductDetailIntent.PaneLaunched -> copy(isLoading = true)
            is ProductDetailIntent.LoadSuccess -> copy(isLoading = false, product = intent.product)
            is ProductDetailIntent.LoadFailure -> copy(isLoading = false)
            is ProductDetailIntent.DeleteClicked -> copy(isLoading = true)
            is ProductDetailIntent.DeleteSuccess -> copy(isLoading = false)
            is ProductDetailIntent.DeleteFailure -> copy(isLoading = false)
            is ProductDetailIntent.BackClicked,
            is ProductDetailIntent.EditClicked,
            -> this // Navigation is a side effect
        }
}
