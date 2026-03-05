package com.buildkt.supermarket.feature.orders

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderStatus

@Immutable
data class OrdersUiState(
    val isLoading: Boolean = true,
    val orders: List<OrderSummary> = emptyList(),
    val selectedFilter: OrderFilter = OrderFilter.ALL,
    val error: String? = null,
) {
    val filteredOrders: List<OrderSummary>
        get() = when (selectedFilter) {
            OrderFilter.ALL -> orders
            OrderFilter.ACTIVE -> orders.filter {
                it.status in listOf(
                    OrderStatus.PENDING,
                    OrderStatus.CONFIRMED,
                    OrderStatus.PROCESSING,
                    OrderStatus.SHIPPED,
                    OrderStatus.OUT_FOR_DELIVERY,
                )
            }
            OrderFilter.COMPLETED -> orders.filter { it.status == OrderStatus.DELIVERED }
            OrderFilter.CANCELLED -> orders.filter { it.status == OrderStatus.CANCELLED }
        }
}

@Immutable
data class OrderSummary(
    val id: String,
    val orderNumber: String,
    val date: String,
    val status: OrderStatus,
    val itemCount: Int,
    val total: String,
    val thumbnailUrl: String?,
    val order: Order,
)

enum class OrderFilter(val displayName: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
}
