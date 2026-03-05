package com.buildkt.supermarket.feature.orders

import com.buildkt.mvi.TriggersSideEffect

sealed interface OrdersIntent {

    @TriggersSideEffect
    data object PaneLaunched : OrdersIntent

    @TriggersSideEffect
    data object BackClicked : OrdersIntent

    @TriggersSideEffect
    data object Refresh : OrdersIntent

    data class FilterSelected(val filter: OrderFilter) : OrdersIntent

    @TriggersSideEffect
    data class OrderClicked(val orderId: String) : OrdersIntent

    sealed interface LoadResult : OrdersIntent {
        data class Success(val orders: List<OrderSummary>) : LoadResult
        data class Failure(val message: String) : LoadResult
    }
}
