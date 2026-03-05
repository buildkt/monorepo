package com.buildkt.supermarket.feature.orders

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.OrderRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun loadOrders(repository: OrderRepository) =
    sideEffect<OrdersUiState, OrdersIntent> { _, _ ->
        try {
            val orders = repository.getOrders()
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

            OrdersIntent.LoadResult.Success(
                orders = orders.map { order ->
                    OrderSummary(
                        id = order.id,
                        orderNumber = order.id.take(8).uppercase(),
                        date = dateFormat.format(Date(order.createdAt)),
                        status = order.status,
                        itemCount = order.items.sumOf { it.quantity },
                        total = "$${String.format("%.2f", order.total)}",
                        thumbnailUrl = order.items.firstOrNull()?.productImageUrl,
                        order = order,
                    )
                }
            )
        } catch (e: Exception) {
            OrdersIntent.LoadResult.Failure(
                message = e.message ?: "Failed to load orders"
            )
        }
    }
