package com.buildkt.supermarket.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.CartItem

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val quantity: Int,
)

data class CartItemWithProduct(
    @Embedded val cartItem: CartItemEntity,
    @Embedded(prefix = "product_") val product: ProductEntity,
) {
    fun toDomain(): CartItem = CartItem(
        id = cartItem.id,
        product = product.toDomain(),
        quantity = cartItem.quantity,
    )
}
