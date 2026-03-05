package com.buildkt.supermarket.feature.cart

import com.buildkt.mvi.TriggersSideEffect

sealed interface CartIntent {

    @TriggersSideEffect
    data object PaneLaunched : CartIntent

    @TriggersSideEffect
    data object BackClicked : CartIntent

    @TriggersSideEffect
    data class QuantityIncreased(val itemId: String) : CartIntent

    @TriggersSideEffect
    data class QuantityDecreased(val itemId: String) : CartIntent

    @TriggersSideEffect
    data class RemoveItemClicked(val itemId: String) : CartIntent

    @TriggersSideEffect
    data object CheckoutClicked : CartIntent

    @TriggersSideEffect
    data object ContinueShoppingClicked : CartIntent

    data class CartUpdated(
        val items: List<CartItemUiModel>,
        val subtotal: String,
        val tax: String,
        val total: String,
    ) : CartIntent

    data class Error(val message: String) : CartIntent
}
