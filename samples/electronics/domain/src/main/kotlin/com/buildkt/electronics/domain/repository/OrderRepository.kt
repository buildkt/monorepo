package com.buildkt.electronics.domain.repository

import com.buildkt.electronics.domain.Order
import com.buildkt.electronics.domain.OrderStatus

interface OrderRepository {

    suspend fun getByBuyerId(buyerId: String): List<Order>

    suspend fun getBySellerId(sellerId: String): List<Order>

    suspend fun getById(id: String): Order?

    suspend fun create(order: Order): Order

    suspend fun updateStatus(orderId: String, status: OrderStatus)
}
