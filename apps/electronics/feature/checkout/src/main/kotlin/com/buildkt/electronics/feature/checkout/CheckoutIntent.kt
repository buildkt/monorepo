package com.buildkt.electronics.feature.checkout

import com.buildkt.mvi.TriggersSideEffect

sealed interface CheckoutIntent {

    @TriggersSideEffect
    data class LoadCheckoutInfo(val productId: String) : CheckoutIntent

    data class CheckoutInfoLoaded(val uiState: CheckoutUiState) : CheckoutIntent

    data object CheckoutInfoLoadFailed : CheckoutIntent

    @TriggersSideEffect
    data object BackClicked : CheckoutIntent

    @TriggersSideEffect
    data object AddressClicked : CheckoutIntent

    @TriggersSideEffect
    data object PhoneNumberClicked : CheckoutIntent

    @TriggersSideEffect
    data object DeliveryTimeClicked : CheckoutIntent

    @TriggersSideEffect
    data object PaymentMethodClicked : CheckoutIntent

    @TriggersSideEffect
    data object PlaceOrderClicked : CheckoutIntent

    sealed interface PlaceOrderResult : CheckoutIntent {
        @TriggersSideEffect
        data object Success : PlaceOrderResult

        data class Failure(val message: String) : PlaceOrderResult
    }
}
