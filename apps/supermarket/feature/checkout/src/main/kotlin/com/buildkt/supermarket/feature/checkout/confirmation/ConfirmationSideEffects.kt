package com.buildkt.supermarket.feature.checkout.confirmation

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.OrderRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun loadOrderDetails(repository: OrderRepository, orderId: String) =
    sideEffect<ConfirmationUiState, ConfirmationIntent> { _, _ ->
        try {
            val order = repository.getById(orderId)
            if (order != null) {
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                ConfirmationIntent.OrderLoaded(
                    orderNumber = order.id.take(8).uppercase(),
                    estimatedDelivery = order.estimatedDelivery?.let { dateFormat.format(Date(it)) }
                        ?: "TBD",
                    total = "$${String.format("%.2f", order.total)}",
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
