package com.buildkt.supermarket.domain

data class Order(
    val id: String,
    val userId: String,
    val items: List<OrderItem>,
    val status: OrderStatus,
    val shippingAddress: Address,
    val deliveryMethod: DeliveryMethod,
    val paymentMethodId: String,
    val subtotal: Double,
    val shippingCost: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val createdAt: Long,
    val estimatedDelivery: Long?,
    val deliveredAt: Long?,
)

data class OrderItem(
    val productId: String,
    val productTitle: String,
    val productImageUrl: String,
    val quantity: Int,
    val unitPrice: Double,
) {
    val subtotal: Double get() = unitPrice * quantity
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
}

enum class DeliveryMethod(val displayName: String, val baseCost: Double) {
    STANDARD("Standard Delivery", 4.99),
    EXPRESS("Express Delivery", 9.99),
    STORE_PICKUP("Store Pickup", 0.0),
}
