package com.buildkt.supermarket.feature.checkout.confirmation

import com.buildkt.mvi.TriggersSideEffect

sealed interface ConfirmationIntent {

    @TriggersSideEffect
    data object PaneLaunched : ConfirmationIntent

    @TriggersSideEffect
    data object TrackOrderClicked : ConfirmationIntent

    @TriggersSideEffect
    data object ContinueShoppingClicked : ConfirmationIntent

    @TriggersSideEffect
    data object ViewOrderDetailsClicked : ConfirmationIntent

    data class OrderLoaded(
        val orderNumber: String,
        val estimatedDelivery: String,
        val total: String,
    ) : ConfirmationIntent
}
