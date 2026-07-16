package com.buildkt.supermarket.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderItem
import com.buildkt.supermarket.domain.OrderStatus

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val items: List<OrderItemData>,
    val status: OrderStatus,
    @Embedded(prefix = "shipping_") val shippingAddress: AddressEmbedded,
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
) {
    fun toDomain(): Order = Order(
        id = id,
        userId = userId,
        items = items.map { it.toOrderItem() },
        status = status,
        shippingAddress = shippingAddress.toAddress(),
        deliveryMethod = deliveryMethod,
        paymentMethodId = paymentMethodId,
        subtotal = subtotal,
        shippingCost = shippingCost,
        tax = tax,
        discount = discount,
        total = total,
        createdAt = createdAt,
        estimatedDelivery = estimatedDelivery,
        deliveredAt = deliveredAt,
    )
}

data class AddressEmbedded(
    val id: String,
    val fullName: String,
    val phone: String,
    val streetAddress: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val isDefault: Boolean,
) {
    fun toAddress(): Address = Address(
        id = id,
        fullName = fullName,
        phone = phone,
        streetAddress = streetAddress,
        city = city,
        state = state,
        postalCode = postalCode,
        country = country,
        isDefault = isDefault,
    )
}

fun Address.toEmbedded(): AddressEmbedded = AddressEmbedded(
    id = id,
    fullName = fullName,
    phone = phone,
    streetAddress = streetAddress,
    city = city,
    state = state,
    postalCode = postalCode,
    country = country,
    isDefault = isDefault,
)

fun OrderItemData.toOrderItem(): OrderItem = OrderItem(
    productId = productId,
    productTitle = productTitle,
    productImageUrl = productImageUrl,
    quantity = quantity,
    unitPrice = unitPrice,
)

fun OrderItem.toData(): OrderItemData = OrderItemData(
    productId = productId,
    productTitle = productTitle,
    productImageUrl = productImageUrl,
    quantity = quantity,
    unitPrice = unitPrice,
)

fun Order.toEntity(): OrderEntity = OrderEntity(
    id = id,
    userId = userId,
    items = items.map { it.toData() },
    status = status,
    shippingAddress = shippingAddress.toEmbedded(),
    deliveryMethod = deliveryMethod,
    paymentMethodId = paymentMethodId,
    subtotal = subtotal,
    shippingCost = shippingCost,
    tax = tax,
    discount = discount,
    total = total,
    createdAt = createdAt,
    estimatedDelivery = estimatedDelivery,
    deliveredAt = deliveredAt,
)
