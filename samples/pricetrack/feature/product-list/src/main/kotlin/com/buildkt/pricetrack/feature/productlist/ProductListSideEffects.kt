package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductListUiState::class)
class ProductListSideEffectsImpl @Inject constructor(private val productRepository: ProductRepository,) :
    ProductListSideEffectMap() {

    override val handleSavedState = handleSavedState()

    override val loadProductList = loadProducts(productRepository)

    override val refreshProductList = loadProducts(productRepository)

    override val restoreDeletedProductAccepted = restoreProduct(productRepository)

    override val restoreDeletedProductResultSuccess = loadProducts(productRepository)
}

internal fun handleSavedState() = sideEffect<ProductListUiState, ProductListIntent> { _, intent ->
    if (intent !is ProductListIntent.HandleSavedState) {
        error("handleSavedState only handles ProductListIntent.HandleSavedState. Current intent is $intent")
    }

    when (val result = intent.savedState) {
        is ProductListSavedState.ProductDeleted -> ProductListIntent.PromptForRestoreDeletedProduct(
            productId = result.productId
        )
    }
}

internal fun loadProducts(repository: ProductRepository) = sideEffect<ProductListUiState, ProductListIntent> { _, _ ->
    try {
        val productsFlow = repository.getPagedAll()
        ProductListIntent.LoadProductListResult.Success(products = productsFlow)
    } catch (e: Exception) {
        ProductListIntent.LoadProductListResult.Failure(error = e)
    }
}

internal fun restoreProduct(repository: ProductRepository) = sideEffect<ProductListUiState, ProductListIntent> {
        _,
        intent
    ->
    if (intent !is ProductListIntent.RestoreDeletedProductAccepted) {
        error("restoreProduct only handles ProductListIntent.RestoreProductAccepted. Current intent is $intent")
    }

    when (val restoredProduct = repository.restore(intent.productId)) {
        null -> ProductListIntent.RestoreDeletedProductResult.Failure(
            productId = intent.productId,
            error = IllegalStateException("Cannot restore product ${intent.productId}")
        )
        else -> ProductListIntent.RestoreDeletedProductResult.Success(
            product = restoredProduct
        )
    }
}
