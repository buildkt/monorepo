package com.fabrik.feature.checkout

sealed interface CheckoutIntent {

    data class LoadCheckoutInfo(val restaurantId: String) : CheckoutIntent
    data class CheckoutInfoLoaded(val uiState: CheckoutUiState) : CheckoutIntent
    data object CheckoutInfoLoadFailed : CheckoutIntent

    data object BackClicked : CheckoutIntent
    data object AddressClicked : CheckoutIntent
    data object PhoneNumberClicked : CheckoutIntent
    data object DeliveryTimeClicked : CheckoutIntent
    data object OrderSummaryClicked : CheckoutIntent
    data object SendAsGiftClicked : CheckoutIntent
    data object AddPromoCodeClicked : CheckoutIntent
    data object PaymentMethodClicked : CheckoutIntent
    data object PlaceOrderClicked : CheckoutIntent
}
