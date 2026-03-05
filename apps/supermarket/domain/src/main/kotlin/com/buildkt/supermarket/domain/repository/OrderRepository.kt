package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderStatus

interface OrderRepository {
    suspend fun getOrders(): List<Order>
    suspend fun getById(id: String): Order?
    suspend fun getByStatus(status: OrderStatus): List<Order>
    suspend fun createOrder(order: Order): Order
    suspend fun cancelOrder(id: String)
}
