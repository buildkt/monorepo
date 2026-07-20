package com.buildkt.supermarket.feature.cart

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.repository.CartRepository
import javax.inject.Inject

@MviSideEffects(uiState = CartUiState::class)
class CartSideEffects @Inject constructor(
    private val cartRepository: CartRepository,
) : CartSideEffectMap {

    override val paneLaunched = observeCart(cartRepository)
    override val backClicked = navigateToEvent(NavigationEvent.PopBack)
    override val quantityIncreased = increaseQuantity(cartRepository)
    override val quantityDecreased = decreaseQuantity(cartRepository)
    override val removeItemClicked = removeItem(cartRepository)
    override val checkoutClicked = navigateToRoute { _, _ -> "supermarket/checkout/shipping" }
    override val continueShoppingClicked = navigateToRoute { _, _ -> "supermarket/products" }

    override val cartUpdated = null
    override val error = null
}
