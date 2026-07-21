package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.Reducer

val ProductDetailReducer: Reducer<ProductDetailUiState, ProductDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductDetailIntent.PaneLaunched,
        is ProductDetailIntent.DeletePriceClicked,
        is ProductDetailIntent.DeleteProductClicked -> state.copy(isLoading = true, error = null)

        is ProductDetailIntent.LoadDetailResult.Success -> state.copy(
            isLoading = false,
            product = intent.product,
            prices = intent.prices,
            error = null,
        )

        is ProductDetailIntent.LoadDetailResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductDetailIntent.DeletePriceResult.Success -> state
        is ProductDetailIntent.DeletePriceResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductDetailIntent.DeleteProductResult.Success -> state.copy(
            isLoading = false,
            isDeleted = true,
        )
        is ProductDetailIntent.DeleteProductResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductDetailIntent.BackClicked,
        is ProductDetailIntent.EditProductClicked,
        is ProductDetailIntent.AddPriceClicked,
        is ProductDetailIntent.EditPriceClicked -> state
    }
}
