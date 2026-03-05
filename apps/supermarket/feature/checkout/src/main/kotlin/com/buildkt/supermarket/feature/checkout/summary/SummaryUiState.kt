package com.buildkt.supermarket.feature.checkout.summary

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.CartItem
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.PaymentMethod

@Immutable
data class SummaryUiState(
    val isLoading: Boolean = true,
    val shippingAddress: AddressSummary? = null,
    val deliveryMethod: DeliveryMethod = DeliveryMethod.STANDARD,
    val paymentMethod: PaymentSummary? = null,
    val items: List<OrderItemSummary> = emptyList(),
    val subtotal: String = "$0.00",
    val shipping: String = "$0.00",
    val tax: String = "$0.00",
    val discount: String = "$0.00",
    val total: String = "$0.00",
    val promoCode: String = "",
    val promoCodeError: String? = null,
    val promoApplied: Boolean = false,
    val termsAccepted: Boolean = false,
    val error: String? = null,
) {
    val canPlaceOrder: Boolean
        get() = shippingAddress != null &&
            paymentMethod != null &&
            items.isNotEmpty() &&
            termsAccepted &&
            !isLoading
}

@Immutable
data class AddressSummary(
    val fullName: String,
    val formattedAddress: String,
    val address: Address,
)

@Immutable
data class PaymentSummary(
    val cardType: String,
    val maskedNumber: String,
    val paymentMethod: PaymentMethod,
)

@Immutable
data class OrderItemSummary(
    val productId: String,
    val title: String,
    val imageUrl: String,
    val quantity: Int,
    val unitPrice: String,
    val subtotal: String,
) {
    companion object {
        fun from(cartItem: CartItem): OrderItemSummary = OrderItemSummary(
            productId = cartItem.product.id,
            title = cartItem.product.title,
            imageUrl = cartItem.product.imageUrl,
            quantity = cartItem.quantity,
            unitPrice = "$${String.format("%.2f", cartItem.product.price)}",
            subtotal = "$${String.format("%.2f", cartItem.subtotal)}",
        )
    }
}
