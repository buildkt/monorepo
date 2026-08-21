package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.Reducer

val ProductDetailReducer: Reducer<ProductDetailUiState, ProductDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductDetailIntent.LoadProduct,
        is ProductDetailIntent.DeleteProduct -> state.copy(
            isLoading = true,
            error = null
        )

        is ProductDetailIntent.LoadProductResult.Success -> state.copy(
            isLoading = false,
            productId = intent.product.id,
            productName = intent.product.name,
            productHelperText = intent.product.helperText,
            imageUrl = intent.product.imageUrl,
            prices = intent.prices.map { PriceWithSupermarketUiState(it) },
            error = null,
        )

        is ProductDetailIntent.LoadProductResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is ProductDetailIntent.DeleteProductResult.Success,
        is ProductDetailIntent.DeleteProductResult.Failure,
        is ProductDetailIntent.NavigateBack,
        is ProductDetailIntent.EditProduct,
        is ProductDetailIntent.AddPrice,
        is ProductDetailIntent.EditPrice -> state
    }
}
