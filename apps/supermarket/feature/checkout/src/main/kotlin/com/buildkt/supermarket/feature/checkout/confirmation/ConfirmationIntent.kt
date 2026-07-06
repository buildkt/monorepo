package com.buildkt.supermarket.feature.checkout.confirmation

sealed interface ConfirmationIntent {
    data object PaneLaunched : ConfirmationIntent
    data object TrackOrderClicked : ConfirmationIntent
    data object ContinueShoppingClicked : ConfirmationIntent
    data object ViewOrderDetailsClicked : ConfirmationIntent

    data class OrderLoaded(val orderNumber: String, val estimatedDelivery: String, val total: String,) :
        ConfirmationIntent
}
