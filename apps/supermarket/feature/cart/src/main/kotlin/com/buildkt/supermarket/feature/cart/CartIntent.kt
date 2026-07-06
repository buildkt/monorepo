package com.buildkt.supermarket.feature.cart

sealed interface CartIntent {
    data object PaneLaunched : CartIntent
    data object BackClicked : CartIntent
    data class QuantityIncreased(val itemId: String) : CartIntent
    data class QuantityDecreased(val itemId: String) : CartIntent
    data class RemoveItemClicked(val itemId: String) : CartIntent
    data object CheckoutClicked : CartIntent
    data object ContinueShoppingClicked : CartIntent

    data class CartUpdated(
        val items: List<CartItemUiModel>,
        val subtotal: String,
        val tax: String,
        val total: String,
    ) : CartIntent

    data class Error(val message: String) : CartIntent
}
