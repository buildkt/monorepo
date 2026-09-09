package com.buildkt.supermarket.feature.checkout.confirmation

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.CheckoutSession
import com.buildkt.supermarket.domain.repository.OrderRepository
import javax.inject.Inject

@MviSideEffects(uiState = ConfirmationUiState::class)
class ConfirmationSideEffectsImpl @Inject constructor(
    private val orderRepository: OrderRepository,
    private val checkoutSession: CheckoutSession,
) : ConfirmationSideEffectMap {

    override val paneLaunched = loadOrderDetails(orderRepository, checkoutSession.lastOrderId)

    override val continueShoppingClicked = navigateToRoute { _, _ ->
        checkoutSession.clear()
        "supermarket/home"
    }

    override val trackOrderClicked = navigateToRoute { _, _ -> "supermarket/orders" }
    override val viewOrderDetailsClicked = navigateToRoute { _, _ -> "supermarket/orders" }

    override val orderLoaded = null
}
