package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.Reducer

val ProductDetailReducer: Reducer<ProductDetailUiState, ProductDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductDetailIntent.PaneLaunched,
        is ProductDetailIntent.DeleteProductClicked -> ProductDetailUiState.Loading(
            snackbarHostState = state.snackbarHostState
        )

        is ProductDetailIntent.LoadDetailResult.Success -> ProductDetailUiState.Success(
            snackbarHostState = state.snackbarHostState,
            product = intent.product,
            prices = intent.prices,
        )

        is ProductDetailIntent.LoadDetailResult.Failure -> ProductDetailUiState.Failure(
            snackbarHostState = state.snackbarHostState,
            error = intent.message,
        )

        is ProductDetailIntent.DeleteProductResult.Success,
        is ProductDetailIntent.DeleteProductResult.Failure,
        is ProductDetailIntent.BackClicked,
        is ProductDetailIntent.EditProductClicked,
        is ProductDetailIntent.AddPriceClicked,
        is ProductDetailIntent.EditPriceClicked -> state
    }
}
