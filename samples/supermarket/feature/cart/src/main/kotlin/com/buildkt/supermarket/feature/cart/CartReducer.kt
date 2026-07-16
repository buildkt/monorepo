package com.buildkt.supermarket.feature.cart

import com.buildkt.mvi.Reducer

val CartReducer: Reducer<CartUiState, CartIntent> = Reducer { state, intent ->
    when (intent) {
        CartIntent.PaneLaunched -> state.copy(isLoading = true, error = null)

        CartIntent.BackClicked,
        CartIntent.CheckoutClicked,
        CartIntent.ContinueShoppingClicked -> state

        is CartIntent.QuantityIncreased,
        is CartIntent.QuantityDecreased,
        is CartIntent.RemoveItemClicked -> state

        is CartIntent.CartUpdated -> state.copy(
            isLoading = false,
            items = intent.items,
            subtotal = intent.subtotal,
            tax = intent.tax,
            total = intent.total,
            error = null,
        )

        is CartIntent.Error -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
