package com.fabrik.feature.product.presentation.detail

import com.fabrik.feature.product.domain.repository.ProductRepository
import com.fabrik.mvi.sideEffect

fun loadProduct(repository: ProductRepository) =
    sideEffect<ProductDetailUiState, ProductDetailIntent> { _, intent ->
        intent as ProductDetailIntent.PaneLaunched
        val product = repository.getProduct(productId = intent.productId)

        ProductDetailIntent.LoadSuccess(product)
    }
