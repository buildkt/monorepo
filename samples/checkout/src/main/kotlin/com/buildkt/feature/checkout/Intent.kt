package com.buildkt.feature.checkout

import com.buildkt.mvi.WithSideEffect

sealed interface CheckoutIntent {

    @WithSideEffect
    data class LoadCheckoutInfo(val restaurantId: String) : CheckoutIntent
    @WithSideEffect
    data class CheckoutInfoLoaded(val uiState: CheckoutUiState) : CheckoutIntent
    @WithSideEffect
    data object CheckoutInfoLoadFailed : CheckoutIntent
    @WithSideEffect
    data object BackClicked : CheckoutIntent
    @WithSideEffect
    data object AddressClicked : CheckoutIntent
    @WithSideEffect
    data object PhoneNumberClicked : CheckoutIntent
    @WithSideEffect
    data object DeliveryTimeClicked : CheckoutIntent
    @WithSideEffect
    data object OrderSummaryClicked : CheckoutIntent
    @WithSideEffect
    data object SendAsGiftClicked : CheckoutIntent
    @WithSideEffect
    data object AddPromoCodeClicked : CheckoutIntent
    @WithSideEffect
    data object PaymentMethodClicked : CheckoutIntent
    @WithSideEffect
    data object PlaceOrderClicked : CheckoutIntent
}
