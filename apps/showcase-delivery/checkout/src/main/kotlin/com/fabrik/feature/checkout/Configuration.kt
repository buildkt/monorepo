package com.fabrik.feature.checkout

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.PopBackSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CheckoutConfiguration(
    val route: String,
    val sideEffects: SideEffects = SideEffects(),
)

data class SideEffects(
    val loadCheckoutData: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val placeOrder: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),

    val onBackClicked: SideEffect<CheckoutUiState, CheckoutIntent> = PopBackSideEffect(),
    val onAddressClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onPhoneNumberClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onDeliveryTimeClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onSendAsGiftClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onAddPromoCodeClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onPaymentMethodClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect(),
    val onOrderSummaryClicked: SideEffect<CheckoutUiState, CheckoutIntent> = NoOpSideEffect()
)
