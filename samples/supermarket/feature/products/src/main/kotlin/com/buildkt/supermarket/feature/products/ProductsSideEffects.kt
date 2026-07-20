package com.buildkt.supermarket.feature.products

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductsUiState::class)
class ProductsSideEffects @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
) : ProductsSideEffectMap {

    override val paneLaunched = loadProducts(productRepository)
    override val searchQueryChanged = loadProducts(productRepository)
    override val categorySelected = loadProducts(productRepository)
    override val productClicked = loadProductDetail(productRepository)
    override val addToCartClicked = addToCart(cartRepository)
    override val addToCartResultSuccess = showSnackbar(message = "Added to cart")
    override val cartClicked = navigateToRoute { _, _ -> "supermarket/cart" }

    override val backClicked = null
    override val quantityChanged = null
    override val retryClicked = null
    override val loadResultSuccess = null
    override val loadResultFailure = null
    override val productDetailResultSuccess = null
    override val productDetailResultFailure = null
    override val addToCartResultFailure = null
}
