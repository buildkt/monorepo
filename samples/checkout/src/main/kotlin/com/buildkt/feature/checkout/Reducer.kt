package com.buildkt.feature.checkout

import com.buildkt.mvi.Reducer

fun checkoutReducer() = Reducer<CheckoutUiState, CheckoutIntent> { state, intent ->

    when (intent) {
        is CheckoutIntent.LoadCheckoutInfo -> state.copy(isLoading = true)
        is CheckoutIntent.CheckoutInfoLoaded -> intent.uiState
        is CheckoutIntent.CheckoutInfoLoadFailed -> state.copy(isLoading = false)
        else -> state
    }
}
