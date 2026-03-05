package com.buildkt.supermarket.domain

data class CartItem(
    val id: String,
    val product: Product,
    val quantity: Int,
) {
    val subtotal: Double get() = product.price * quantity
}
