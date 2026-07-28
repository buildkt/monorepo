package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductDetailUiState::class)
class ProductDetailSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
    private val priceRepository: PriceRepository,
) : ProductDetailSideEffectMap() {

    override val paneLaunched = loadProductDetail(productRepository, priceRepository)

    override val deleteProductClicked = deleteProduct(productRepository)
}


internal fun deleteProduct(productRepository: ProductRepository) = sideEffect<ProductDetailUiState, ProductDetailIntent> { state, intent ->
    if (intent !is ProductDetailIntent.DeleteProductClicked) return@sideEffect null
    if (state !is ProductDetailUiState.Success) return@sideEffect null

    try {
        productRepository.delete(id = state.productId)

        ProductDetailIntent.DeleteProductResult.Success(productId = state.productId)
    } catch (e: Exception) {
        ProductDetailIntent.DeleteProductResult.Failure(e.message.orEmpty())
    }
}

internal fun loadProductDetail(
    productRepository: ProductRepository,
    priceRepository: PriceRepository,
) = sideEffect<ProductDetailUiState, ProductDetailIntent> { _, intent ->
    intent as ProductDetailIntent.PaneLaunched
    try {
        val product = productRepository.getById(intent.productId)
            ?: return@sideEffect ProductDetailIntent.LoadDetailResult.Failure("Product not found.")
        val prices = priceRepository.getPricesForProduct(intent.productId)
        ProductDetailIntent.LoadDetailResult.Success(product = product, prices = prices)
    } catch (e: Exception) {
        ProductDetailIntent.LoadDetailResult.Failure(e.message.orEmpty())
    }
}
