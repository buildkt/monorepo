package com.buildkt.feature.product.presentation.list

import com.buildkt.mvi.Reducer

class ProductListReducer : Reducer<ProductListUiState, ProductListIntent>() {
    override fun ProductListUiState.reduce(intent: ProductListIntent): ProductListUiState =
        when (intent) {
            is ProductListIntent.PaneLaunched -> this // Side effect handles loading
            is ProductListIntent.ProductsLoaded -> copy(products = intent.products)
            is ProductListIntent.ProductClicked,
            is ProductListIntent.AddProductClicked,
            -> this // Navigation is a side effect
        }
}
