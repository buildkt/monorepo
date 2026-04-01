package com.buildkt.feature.checkout

import com.buildkt.mvi.TriggersSideEffect

sealed interface CheckoutIntent {

    @TriggersSideEffect
    data class LoadCheckoutInfo(val restaurantId: String) : CheckoutIntent

    @TriggersSideEffect
    data class CheckoutInfoLoaded(val uiState: CheckoutUiState) : CheckoutIntent

    @TriggersSideEffect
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
    data object OrderSummaryClicked : CheckoutIntent

    @TriggersSideEffect
    data object SendAsGiftClicked : CheckoutIntent

    @TriggersSideEffect
    data object AddPromoCodeClicked : CheckoutIntent

    @TriggersSideEffect
    data object PaymentMethodClicked : CheckoutIntent

    @TriggersSideEffect
    data object PlaceOrderClicked : CheckoutIntent
}
