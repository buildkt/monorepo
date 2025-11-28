package com.fabrik.feature.product.presentation.list

import com.fabrik.feature.product.domain.repository.ProductRepository
import com.fabrik.mvi.sideEffect

fun loadProducts(repository: ProductRepository) =
    sideEffect<ProductListUiState, ProductListIntent> { _, _ ->
        val products = repository.getProducts()

        ProductListIntent.ProductsLoaded(products = products)

    }
