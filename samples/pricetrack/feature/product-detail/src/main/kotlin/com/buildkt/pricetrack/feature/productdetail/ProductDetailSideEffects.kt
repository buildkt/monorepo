package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ProductDetailUiState::class)
class ProductDetailSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
    private val priceRepository: PriceRepository,
) : ProductDetailSideEffectMap() {

    override val loadProduct = loadProductDetail(productRepository, priceRepository)

    override val deleteProduct = deleteProduct(productRepository)
}

internal fun deleteProduct(productRepository: ProductRepository) =
    sideEffect<ProductDetailUiState, ProductDetailIntent> {
            state,
            intent
        ->
        if (intent !is ProductDetailIntent.DeleteProduct) return@sideEffect null
        if (state.productId.isEmpty()) return@sideEffect null

        try {
            productRepository.delete(id = state.productId)

            ProductDetailIntent.DeleteProductResult.Success(productId = state.productId)
        } catch (e: AppErrorException) {
            ProductDetailIntent.DeleteProductResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ProductDetailIntent.DeleteProductResult.Failure(AppError.Unknown(e))
        }
    }

internal fun loadProductDetail(
    productRepository: ProductRepository,
    priceRepository: PriceRepository,
) = sideEffect<ProductDetailUiState, ProductDetailIntent> { _, intent ->
    intent as ProductDetailIntent.LoadProduct
    try {
        val product = productRepository.getProductById(intent.productId)
            ?: return@sideEffect ProductDetailIntent.LoadProductResult.Failure(
                AppError.Unknown(IllegalStateException("Product not found."))
            )
        val prices = priceRepository.getPricesForProduct(intent.productId)
        ProductDetailIntent.LoadProductResult.Success(product = product, prices = prices)
    } catch (e: AppErrorException) {
        ProductDetailIntent.LoadProductResult.Failure(e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        ProductDetailIntent.LoadProductResult.Failure(AppError.Unknown(e))
    }
}
