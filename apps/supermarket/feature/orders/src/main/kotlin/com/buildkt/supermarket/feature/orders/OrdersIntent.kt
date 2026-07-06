package com.buildkt.supermarket.feature.orders

sealed interface OrdersIntent {
    data object PaneLaunched : OrdersIntent
    data object BackClicked : OrdersIntent
    data object Refresh : OrdersIntent

    data class FilterSelected(val filter: OrderFilter) : OrdersIntent
    data class OrderClicked(val orderId: String) : OrdersIntent

    sealed interface LoadResult : OrdersIntent {
        data class Success(val orders: List<OrderSummary>) : LoadResult
        data class Failure(val message: String) : LoadResult
    }
}
