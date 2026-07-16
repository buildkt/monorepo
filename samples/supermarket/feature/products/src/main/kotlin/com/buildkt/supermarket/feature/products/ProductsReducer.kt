package com.buildkt.supermarket.feature.products

import com.buildkt.mvi.Reducer

val ProductsReducer: Reducer<ProductsUiState, ProductsIntent> = Reducer { state, intent ->
    when (intent) {
        ProductsIntent.PaneLaunched -> state.copy(isLoading = true, error = null)

        is ProductsIntent.SearchQueryChanged -> state.copy(
            searchQuery = intent.query,
            isLoading = true,
        )

        is ProductsIntent.CategorySelected -> state.copy(
            selectedCategory = intent.category,
            categories = state.categories.map { chip ->
                chip.copy(isSelected = chip.category == intent.category)
            },
            isLoading = true,
        )

        is ProductsIntent.ProductClicked -> state.copy(isLoading = true)

        ProductsIntent.DismissProductDetail -> state.copy(
            selectedProduct = null,
            addToCartQuantity = 1,
        )

        is ProductsIntent.QuantityChanged -> state.copy(
            addToCartQuantity = intent.quantity.coerceAtLeast(1),
        )

        ProductsIntent.AddToCartClicked -> state

        ProductsIntent.CartClicked -> state

        is ProductsIntent.CartCountUpdated -> state.copy(cartItemCount = intent.count)

        is ProductsIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            products = intent.products,
            categories = intent.categories,
            error = null,
        )

        is ProductsIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ProductsIntent.ProductDetailResult.Success -> state.copy(
            isLoading = false,
            selectedProduct = intent.product,
            addToCartQuantity = 1,
        )

        is ProductsIntent.ProductDetailResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        ProductsIntent.AddToCartResult.Success -> state.copy(
            selectedProduct = null,
            addToCartQuantity = 1,
        )

        is ProductsIntent.AddToCartResult.Failure -> state.copy(
            error = intent.message,
        )
    }
}
