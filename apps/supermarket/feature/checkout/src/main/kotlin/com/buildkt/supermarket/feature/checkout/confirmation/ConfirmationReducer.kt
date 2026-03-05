package com.buildkt.supermarket.feature.checkout.confirmation

import com.buildkt.mvi.Reducer

val ConfirmationReducer: Reducer<ConfirmationUiState, ConfirmationIntent> =
    Reducer { state, intent ->
        when (intent) {
            ConfirmationIntent.PaneLaunched,
            ConfirmationIntent.TrackOrderClicked,
            ConfirmationIntent.ContinueShoppingClicked,
            ConfirmationIntent.ViewOrderDetailsClicked -> state

            is ConfirmationIntent.OrderLoaded -> state.copy(
                orderNumber = intent.orderNumber,
                estimatedDelivery = intent.estimatedDelivery,
                total = intent.total,
            )
        }
    }
