package com.buildkt.electronics.feature.checkout

import com.buildkt.mvi.Reducer

val CheckoutReducer: Reducer<CheckoutUiState, CheckoutIntent> = Reducer { state, intent ->
    when (intent) {
        is CheckoutIntent.LoadCheckoutInfo -> state.copy(isLoading = true)

        is CheckoutIntent.CheckoutInfoLoaded -> intent.uiState

        CheckoutIntent.CheckoutInfoLoadFailed -> state.copy(
            isLoading = false,
            error = "Failed to load checkout information",
        )

        CheckoutIntent.BackClicked -> state

        CheckoutIntent.AddressClicked -> state

        CheckoutIntent.PhoneNumberClicked -> state

        CheckoutIntent.DeliveryTimeClicked -> state

        CheckoutIntent.PaymentMethodClicked -> state

        CheckoutIntent.PlaceOrderClicked -> state.copy(isLoading = true)

        CheckoutIntent.PlaceOrderResult.Success -> state.copy(
            isLoading = false,
            isOrderPlaced = true,
        )

        is CheckoutIntent.PlaceOrderResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
