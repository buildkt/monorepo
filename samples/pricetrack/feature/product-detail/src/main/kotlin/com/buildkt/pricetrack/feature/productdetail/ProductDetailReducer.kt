package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.Reducer

val ProductDetailReducer: Reducer<ProductDetailUiState, ProductDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductDetailIntent.LoadProduct,
        is ProductDetailIntent.DeleteProduct -> ProductDetailUiState.Loading

        is ProductDetailIntent.LoadProductResult.Success -> ProductDetailUiState.Success(
            product = intent.product,
            prices = intent.prices,
        )

        is ProductDetailIntent.LoadProductResult.Failure -> ProductDetailUiState.Failure(
            error = intent.message,
        )

        is ProductDetailIntent.DeleteProductResult.Success,
        is ProductDetailIntent.DeleteProductResult.Failure,
        is ProductDetailIntent.NavigateBack,
        is ProductDetailIntent.EditProduct,
        is ProductDetailIntent.AddPrice,
        is ProductDetailIntent.EditPrice -> state
    }
}
