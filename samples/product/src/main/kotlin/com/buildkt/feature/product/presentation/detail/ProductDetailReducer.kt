package com.buildkt.feature.product.presentation.detail

import com.buildkt.mvi.Reducer

val productDetailReducer = Reducer<ProductDetailUiState, ProductDetailIntent> { state, intent ->
    when (intent) {
        is ProductDetailIntent.PaneLaunched -> state.copy(isLoading = true)
        is ProductDetailIntent.LoadSuccess -> state.copy(isLoading = false, product = intent.product)
        is ProductDetailIntent.LoadFailure -> state.copy(isLoading = false)
        is ProductDetailIntent.DeleteClicked -> state.copy(isLoading = true)
        is ProductDetailIntent.DeleteSuccess -> state.copy(isLoading = false)
        is ProductDetailIntent.DeleteFailure -> state.copy(isLoading = false)
        is ProductDetailIntent.ShowMessage -> state.copy(snackbarMessage = intent.message)
        is ProductDetailIntent.DismissSnackbar -> state.copy(snackbarMessage = null)
        is ProductDetailIntent.BackClicked -> state
        is ProductDetailIntent.EditClicked -> state
    }
}
