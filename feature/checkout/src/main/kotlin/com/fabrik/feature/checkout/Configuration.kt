package com.fabrik.feature.checkout

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect

@GenerateConfigurationDsl
data class CheckoutConfiguration(
    val route: String,
    val sideEffects: SideEffects = SideEffects(),
)

data class SideEffects(
    val loadCheckoutData: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val placeOrder: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onBackClicked: SideEffect<CheckoutUiState, CheckoutIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
    val onAddressClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onPhoneNumberClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onDeliveryTimeClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onSendAsGiftClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onAddPromoCodeClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onPaymentMethodClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect(),
    val onOrderSummaryClicked: SideEffect<CheckoutUiState, CheckoutIntent> = noOpSideEffect()
)
