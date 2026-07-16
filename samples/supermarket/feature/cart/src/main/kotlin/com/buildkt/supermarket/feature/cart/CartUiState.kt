package com.buildkt.supermarket.feature.cart

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.CartItem

@Immutable
data class CartUiState(
    val isLoading: Boolean = true,
    val items: List<CartItemUiModel> = emptyList(),
    val subtotal: String = "$0.00",
    val tax: String = "$0.00",
    val total: String = "$0.00",
    val error: String? = null,
) {
    val isEmpty: Boolean get() = items.isEmpty()
    val canCheckout: Boolean get() = items.isNotEmpty() && !isLoading
}

@Immutable
data class CartItemUiModel(
    val id: String,
    val productId: String,
    val title: String,
    val imageUrl: String,
    val unitPrice: String,
    val quantity: Int,
    val subtotal: String,
) {
    companion object {
        fun from(cartItem: CartItem): CartItemUiModel = CartItemUiModel(
            id = cartItem.id,
            productId = cartItem.product.id,
            title = cartItem.product.title,
            imageUrl = cartItem.product.imageUrl,
            unitPrice = "$${String.format("%.2f", cartItem.product.price)}",
            quantity = cartItem.quantity,
            subtotal = "$${String.format("%.2f", cartItem.subtotal)}",
        )
    }
}
