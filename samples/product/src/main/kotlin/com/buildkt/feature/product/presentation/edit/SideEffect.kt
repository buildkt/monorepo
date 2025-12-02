package com.buildkt.feature.product.presentation.edit

import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.mvi.sideEffect

fun loadProduct(repository: ProductRepository) =
    sideEffect<EditProductUiState, EditProductIntent> { _, intent ->
        intent as EditProductIntent.PaneLaunched
        val product = repository.getProduct(productId = intent.productId)

        EditProductIntent.LoadResult.Success(product)
    }
