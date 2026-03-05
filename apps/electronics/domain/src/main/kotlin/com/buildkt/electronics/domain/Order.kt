package com.buildkt.electronics.domain

data class Order(
    val id: String,
    val productId: String,
    val productName: String,
    val productImageUrl: String,
    val productPrice: Double,
    val buyerId: String,
    val sellerId: String,
    val status: OrderStatus,
    val createdAtMillis: Long,
)

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
}
