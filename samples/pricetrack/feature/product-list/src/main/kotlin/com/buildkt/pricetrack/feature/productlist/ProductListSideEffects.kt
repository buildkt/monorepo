package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductListUiState::class)
class ProductListSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
) : ProductListSideEffectMap {

    override val paneLaunched = loadProducts(productRepository)

    override val deleteProductClicked = deleteProduct(productRepository)

    override val addProductClicked = null
    override val productClicked = null
    override val supermarketsClicked = null
    override val loadProductsResultSuccess = null
    override val loadProductsResultFailure = null
    override val deleteProductResultSuccess = null
    override val deleteProductResultFailure = null
    override val refreshRequested = loadProducts(productRepository)
}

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
