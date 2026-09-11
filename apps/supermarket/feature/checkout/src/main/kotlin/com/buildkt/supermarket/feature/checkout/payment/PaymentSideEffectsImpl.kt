package com.buildkt.supermarket.feature.checkout.payment

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.CheckoutSession
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository
import javax.inject.Inject

@MviSideEffects(uiState = PaymentUiState::class)
class PaymentSideEffectsImpl @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository,
    private val checkoutSession: CheckoutSession,
) : PaymentSideEffectMap {

    override val paneLaunched = loadPaymentMethods(paymentMethodRepository)
    override val backClicked = navigateToEvent(NavigationEvent.PopBack)

    override val paymentMethodSelected = null

    override val continueClicked = navigateToRoute { state, _ ->
        checkoutSession.selectedPaymentMethod =
            state.savedPaymentMethods.find { it.id == state.selectedPaymentMethodId }?.paymentMethod
        "supermarket/checkout/summary"
    }

    override val addNewCardClicked = null
    override val cancelNewCardClicked = null
    override val saveCardClicked = saveNewCard(paymentMethodRepository)
    override val cardNumberChanged = null
    override val cardholderNameChanged = null
    override val expiryDateChanged = null
    override val cvvChanged = null
    override val saveCardToggled = null
    override val loadResultSuccess = null
    override val loadResultFailure = null
    override val saveCardResultSuccess = null
    override val saveCardResultFailure = null
}
