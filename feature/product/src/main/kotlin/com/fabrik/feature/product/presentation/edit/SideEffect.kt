package com.fabrik.feature.product.presentation.edit

import com.fabrik.feature.product.domain.repository.ProductRepository
import com.fabrik.feature.product.presentation.detail.ProductDetailIntent
import com.fabrik.feature.product.presentation.detail.ProductDetailUiState
import com.fabrik.feature.product.presentation.list.ProductListIntent
import com.fabrik.feature.product.presentation.list.ProductListUiState
import com.fabrik.mvi.sideEffect

fun loadProduct(repository: ProductRepository) =
    sideEffect<EditProductUiState, EditProductIntent> { _, intent ->
        intent as EditProductIntent.PaneLaunched
        val product = repository.getProduct(productId = intent.productId)

        EditProductIntent.LoadResult.Success(product)
    }
