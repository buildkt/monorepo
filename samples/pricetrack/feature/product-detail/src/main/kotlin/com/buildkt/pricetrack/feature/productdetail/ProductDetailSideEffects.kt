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
) : ProductDetailSideEffectMap {

    override val paneLaunched = loadProductDetail(productRepository, priceRepository)

    override val deletePriceClicked = deletePrice(priceRepository)

    override val deletePriceResultSuccess = reloadAfterDelete(productRepository, priceRepository)

    override val backClicked = null
    override val editProductClicked = null
    override val addPriceClicked = null
    override val editPriceClicked = null
    override val loadDetailResultSuccess = null
    override val loadDetailResultFailure = null
    override val deletePriceResultFailure = null
}


fun loadProductDetail(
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

fun deletePrice(priceRepository: PriceRepository) =
    sideEffect<ProductDetailUiState, ProductDetailIntent> { state, intent ->
        if (intent !is ProductDetailIntent.DeletePriceClicked) return@sideEffect null
        try {
            priceRepository.delete(intent.priceId)
            ProductDetailIntent.DeletePriceResult.Success
        } catch (e: Exception) {
            ProductDetailIntent.DeletePriceResult.Failure(e.message.orEmpty())
        }
    }

fun reloadAfterDelete(
    productRepository: ProductRepository,
    priceRepository: PriceRepository,
) = sideEffect<ProductDetailUiState, ProductDetailIntent> { state, intent ->
    if (intent !is ProductDetailIntent.DeletePriceResult.Success) return@sideEffect null
    val productId = state.product?.id ?: return@sideEffect null
    ProductDetailIntent.PaneLaunched(productId = productId)
}
