package com.buildkt.supermarket.feature.checkout.summary

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.CheckoutSession
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.OrderRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import javax.inject.Inject

@MviSideEffects(uiState = SummaryUiState::class)
class SummarySideEffectsImpl @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val checkoutSession: CheckoutSession,
) : SummarySideEffectMap {

    override val paneLaunched = loadSummary(
        cartRepository,
        checkoutSession.selectedAddress,
        checkoutSession.selectedDeliveryMethod,
        checkoutSession.selectedPaymentMethod,
    )

    override val backClicked = navigateToEvent(NavigationEvent.PopBack)
    override val editShippingClicked = navigateToRoute { _, _ -> "supermarket/checkout/shipping" }
    override val editPaymentClicked = navigateToRoute { _, _ -> "supermarket/checkout/payment" }
    override val applyPromoCode = applyPromoCode()
    override val placeOrderClicked = placeOrder(orderRepository, cartRepository, userRepository)

    override val placeOrderResultSuccess = navigateToRoute { _, intent ->
        if (intent is SummaryIntent.PlaceOrderResult.Success) {
            checkoutSession.lastOrderId = intent.orderId
            "supermarket/checkout/confirmation/${intent.orderId}"
        } else {
            "null"
        }
    }

    override val promoCodeChanged = null
    override val promoResultSuccess = null
    override val promoResultFailure = null
    override val placeOrderResultFailure = null
    override val loadResult = null
}
