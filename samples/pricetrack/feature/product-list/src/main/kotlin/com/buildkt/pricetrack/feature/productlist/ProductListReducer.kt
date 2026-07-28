package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.Reducer

val ProductListReducer: Reducer<ProductListUiState, ProductListIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductListIntent.PaneLaunched,
        is ProductListIntent.RefreshRequested -> state.copy(
            isLoading = true,
            error = null
        )

        is ProductListIntent.LoadProductsResult.Success -> state.copy(
            isLoading = false,
            products = intent.products.map { product -> ProductUiState(product) },
            error = null,
        )

        is ProductListIntent.LoadProductsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductListIntent.AddProductClicked,
        is ProductListIntent.HandleProductListResult,
        is ProductListIntent.ProductClicked,
        is ProductListIntent.ShowRestoreDeletedProductOption,
        is ProductListIntent.SupermarketsClicked -> state
    }
}
