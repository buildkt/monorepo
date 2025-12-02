package com.buildkt.feature.product.presentation.list

import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.mvi.sideEffect

fun loadProducts(repository: ProductRepository) =
    sideEffect<ProductListUiState, ProductListIntent> { _, _ ->
        val products = repository.getProducts()

        ProductListIntent.ProductsLoaded(products = products)
    }
