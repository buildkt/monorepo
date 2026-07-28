package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.parallelSideEffect
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductListUiState::class)
class ProductListSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
) : ProductListSideEffectMap() {

    override val paneLaunched = loadProducts(productRepository)

    override val refreshRequested = loadProducts(productRepository)

    override val handleProductListResult = handleProductListResult()
}

internal fun handleProductListResult() = sideEffect<ProductListUiState, ProductListIntent> { _, intent ->
    if (intent !is ProductListIntent.HandleProductListResult) error("handleProductListResult only handles ProductListIntent.HandleProductListResult. Current intent is $intent")

    when (val result = intent.result) {
        is ProductListResult.ProductDeleted -> ProductListIntent.ShowRestoreDeletedProductOption(productId = result.productId)
    }
}

internal fun loadProducts(repository: ProductRepository) = sideEffect<ProductListUiState, ProductListIntent> { _, _ ->
    try {
        val products = repository.getAll()
        ProductListIntent.LoadProductsResult.Success(products = products)
    } catch (e: Exception) {
        ProductListIntent.LoadProductsResult.Failure(message = e.message.orEmpty())
    }
}
