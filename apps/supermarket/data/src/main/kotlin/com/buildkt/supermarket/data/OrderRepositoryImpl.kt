package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.OrderDao
import com.buildkt.supermarket.data.local.toEntity
import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderStatus
import com.buildkt.supermarket.domain.repository.OrderRepository
import java.util.UUID

class OrderRepositoryImpl(
    private val orderDao: OrderDao,
) : OrderRepository {

    override suspend fun getOrders(): List<Order> =
        orderDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Order? =
        orderDao.getById(id)?.toDomain()

    override suspend fun getByStatus(status: OrderStatus): List<Order> =
        orderDao.getByStatus(status).map { it.toDomain() }

    override suspend fun createOrder(order: Order): Order {
        val withId = order.copy(
            id = UUID.randomUUID().toString(),
            createdAt = System.currentTimeMillis(),
        )
        orderDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun cancelOrder(id: String) {
        orderDao.updateStatus(id, OrderStatus.CANCELLED)
    }
}
