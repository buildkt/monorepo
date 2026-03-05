package com.buildkt.electronics.data

import com.buildkt.electronics.data.local.OrderDao
import com.buildkt.electronics.data.local.toEntity
import com.buildkt.electronics.domain.Order
import com.buildkt.electronics.domain.OrderStatus
import com.buildkt.electronics.domain.repository.OrderRepository
import java.util.UUID

class OrderRepositoryImpl(
    private val orderDao: OrderDao,
) : OrderRepository {

    override suspend fun getByBuyerId(buyerId: String): List<Order> =
        orderDao.getByBuyerId(buyerId).map { it.toDomain() }

    override suspend fun getBySellerId(sellerId: String): List<Order> =
        orderDao.getBySellerId(sellerId).map { it.toDomain() }

    override suspend fun getById(id: String): Order? =
        orderDao.getById(id)?.toDomain()

    override suspend fun create(order: Order): Order {
        val withId = order.copy(id = UUID.randomUUID().toString())
        orderDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun updateStatus(orderId: String, status: OrderStatus) {
        orderDao.updateStatus(orderId, status.name)
    }
}
