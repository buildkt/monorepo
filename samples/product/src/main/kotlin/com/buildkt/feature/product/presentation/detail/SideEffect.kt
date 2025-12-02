package com.buildkt.feature.product.presentation.detail

import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.mvi.sideEffect

fun loadProduct(repository: ProductRepository) =
    sideEffect<ProductDetailUiState, ProductDetailIntent> { _, intent ->
        intent as ProductDetailIntent.PaneLaunched
        val product = repository.getProduct(productId = intent.productId)

        ProductDetailIntent.LoadSuccess(product)
    }
