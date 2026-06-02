package com.buildkt.pricetrack.feature.productlist

import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.mvi.sideEffect

fun loadProducts(repository: ProductRepository) =
    sideEffect<ProductListUiState, ProductListIntent> { _, _ ->
        try {
            val products = repository.getAll()
            ProductListIntent.LoadProductsResult.Success(products = products)
        } catch (e: Exception) {
            ProductListIntent.LoadProductsResult.Failure(message = e.message.orEmpty())
        }
    }

fun deleteProduct(repository: ProductRepository) =
    sideEffect<ProductListUiState, ProductListIntent> { _, intent ->
        if (intent !is ProductListIntent.DeleteProductClicked) return@sideEffect null
        try {
            repository.delete(intent.productId)
            ProductListIntent.DeleteProductResult.Success
        } catch (e: Exception) {
            ProductListIntent.DeleteProductResult.Failure(message = e.message.orEmpty())
        }
    }
