package com.buildkt.electronics.feature.checkout

sealed interface CheckoutIntent {
    data class LoadCheckoutInfo(val productId: String) : CheckoutIntent

    data class CheckoutInfoLoaded(val uiState: CheckoutUiState) : CheckoutIntent

    data object CheckoutInfoLoadFailed : CheckoutIntent
    data object BackClicked : CheckoutIntent
    data object AddressClicked : CheckoutIntent
    data object PhoneNumberClicked : CheckoutIntent
    data object DeliveryTimeClicked : CheckoutIntent
    data object PaymentMethodClicked : CheckoutIntent
    data object PlaceOrderClicked : CheckoutIntent

    sealed interface PlaceOrderResult : CheckoutIntent {
        data object Success : PlaceOrderResult

        data class Failure(val message: String) : PlaceOrderResult
    }
}
