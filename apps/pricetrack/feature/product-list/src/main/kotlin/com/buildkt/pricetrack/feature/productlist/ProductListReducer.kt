package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.Reducer

val ProductListReducer: Reducer<ProductListUiState, ProductListIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductListIntent.PaneLaunched,
        is ProductListIntent.RefreshRequested,
        is ProductListIntent.DeleteProductClicked -> state.copy(isLoading = true, error = null)

        is ProductListIntent.LoadProductsResult.Success -> state.copy(
            isLoading = false,
            products = intent.products,
            error = null,
        )

        is ProductListIntent.LoadProductsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductListIntent.DeleteProductResult.Success -> state

        is ProductListIntent.DeleteProductResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductListIntent.AddProductClicked,
        is ProductListIntent.ProductClicked,
        is ProductListIntent.SupermarketsClicked -> state
    }
}
