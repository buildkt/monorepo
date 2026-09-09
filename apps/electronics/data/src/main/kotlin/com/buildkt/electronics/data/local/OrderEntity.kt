package com.buildkt.electronics.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.electronics.domain.Order
import com.buildkt.electronics.domain.OrderStatus

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val productImageUrl: String,
    val productPrice: Double,
    val buyerId: String,
    val sellerId: String,
    val status: String,
    val createdAtMillis: Long,
) {
    fun toDomain(): Order = Order(
        id = id,
        productId = productId,
        productName = productName,
        productImageUrl = productImageUrl,
        productPrice = productPrice,
        buyerId = buyerId,
        sellerId = sellerId,
        status = OrderStatus.valueOf(status),
        createdAtMillis = createdAtMillis,
    )
}

fun Order.toEntity(): OrderEntity = OrderEntity(
    id = id,
    productId = productId,
    productName = productName,
    productImageUrl = productImageUrl,
    productPrice = productPrice,
    buyerId = buyerId,
    sellerId = sellerId,
    status = status.name,
    createdAtMillis = createdAtMillis,
)
