package com.buildkt.feature.checkout

import com.buildkt.mvi.Reducer

class CheckoutReducer : Reducer<CheckoutUiState, CheckoutIntent>() {

    override fun CheckoutUiState.reduce(intent: CheckoutIntent) = when (intent) {
        is CheckoutIntent.LoadCheckoutInfo -> copy(isLoading = true)
        is CheckoutIntent.CheckoutInfoLoaded -> intent.uiState
        is CheckoutIntent.CheckoutInfoLoadFailed -> copy(isLoading = false)
        else -> this
    }
}
