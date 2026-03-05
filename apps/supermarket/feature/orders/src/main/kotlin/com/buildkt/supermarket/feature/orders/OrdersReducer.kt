package com.buildkt.supermarket.feature.orders

import com.buildkt.mvi.Reducer

val OrdersReducer: Reducer<OrdersUiState, OrdersIntent> = Reducer { state, intent ->
    when (intent) {
        OrdersIntent.PaneLaunched,
        OrdersIntent.Refresh -> state.copy(isLoading = true, error = null)

        OrdersIntent.BackClicked -> state

        is OrdersIntent.FilterSelected -> state.copy(selectedFilter = intent.filter)

        is OrdersIntent.OrderClicked -> state

        is OrdersIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            orders = intent.orders,
            error = null,
        )

        is OrdersIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
