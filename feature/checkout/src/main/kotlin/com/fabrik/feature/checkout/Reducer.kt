package com.fabrik.feature.checkout

import com.fabrik.mvi.Reducer

class CheckoutReducer(
    private val sideEffects: SideEffects,
) : Reducer<CheckoutUiState, CheckoutIntent>() {

    override fun CheckoutUiState.reduce(intent: CheckoutIntent) = when (intent) {
        is CheckoutIntent.LoadCheckoutInfo -> copy(isLoading = true)
        is CheckoutIntent.CheckoutInfoLoaded -> intent.uiState
        is CheckoutIntent.CheckoutInfoLoadFailed -> copy(isLoading = false)
        else -> this
    }

    override fun sideEffect(state: CheckoutUiState, intent: CheckoutIntent) = when (intent) {
        is CheckoutIntent.LoadCheckoutInfo -> sideEffects.loadCheckoutData
        is CheckoutIntent.BackClicked -> sideEffects.onBackClicked
        is CheckoutIntent.AddressClicked -> sideEffects.onAddressClicked
        is CheckoutIntent.PhoneNumberClicked -> sideEffects.onPhoneNumberClicked
        is CheckoutIntent.DeliveryTimeClicked -> sideEffects.onDeliveryTimeClicked
        is CheckoutIntent.SendAsGiftClicked -> sideEffects.onSendAsGiftClicked
        is CheckoutIntent.AddPromoCodeClicked -> sideEffects.onAddPromoCodeClicked
        is CheckoutIntent.PaymentMethodClicked -> sideEffects.onPaymentMethodClicked
        is CheckoutIntent.OrderSummaryClicked -> sideEffects.onOrderSummaryClicked
        is CheckoutIntent.PlaceOrderClicked -> sideEffects.placeOrder
        else -> null
    }
}
