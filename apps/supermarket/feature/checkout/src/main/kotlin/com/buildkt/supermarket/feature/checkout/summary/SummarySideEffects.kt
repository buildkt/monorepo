package com.buildkt.supermarket.feature.checkout.summary

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderItem
import com.buildkt.supermarket.domain.OrderStatus
import com.buildkt.supermarket.domain.PaymentMethod
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.OrderRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

private const val TAX_RATE = 0.08

fun loadSummary(
    cartRepository: CartRepository,
    selectedAddress: Address?,
    selectedDeliveryMethod: DeliveryMethod,
    selectedPaymentMethod: PaymentMethod?,
) = sideEffect<SummaryUiState, SummaryIntent> { _, _ ->
    try {
        val items = cartRepository.getCartItems().first()
        val subtotalValue = items.sumOf { it.subtotal }
        val shippingValue = selectedDeliveryMethod.baseCost
        val taxValue = subtotalValue * TAX_RATE
        val totalValue = subtotalValue + shippingValue + taxValue

        SummaryIntent.LoadResult(
            shippingAddress = selectedAddress?.let { address ->
                AddressSummary(
                    fullName = address.fullName,
                    formattedAddress = address.formattedAddress,
                    address = address,
                )
            },
            deliveryMethod = selectedDeliveryMethod,
            paymentMethod = selectedPaymentMethod?.let { method ->
                PaymentSummary(
                    cardType = method.cardType.displayName,
                    maskedNumber = method.maskedNumber,
                    paymentMethod = method,
                )
            },
            items = items.map { OrderItemSummary.from(it) },
            subtotal = "$${String.format("%.2f", subtotalValue)}",
            shipping = "$${String.format("%.2f", shippingValue)}",
            tax = "$${String.format("%.2f", taxValue)}",
            total = "$${String.format("%.2f", totalValue)}",
        )
    } catch (e: Exception) {
        SummaryIntent.PlaceOrderResult.Failure(
            message = e.message ?: "Failed to load order summary"
        )
    }
}

fun applyPromoCode() = sideEffect<SummaryUiState, SummaryIntent> { state, _ ->
    if (state.promoCode.isBlank()) {
        return@sideEffect SummaryIntent.PromoResult.Failure("Enter a promo code")
    }

    if (state.promoCode.uppercase() == "SAVE10") {
        val subtotal = state.subtotal.removePrefix("$").toDoubleOrNull() ?: 0.0
        val discountValue = subtotal * 0.10
        val currentTotal = state.total.removePrefix("$").toDoubleOrNull() ?: 0.0
        val newTotal = currentTotal - discountValue

        SummaryIntent.PromoResult.Success(
            discount = "-$${String.format("%.2f", discountValue)}",
            newTotal = "$${String.format("%.2f", newTotal)}",
        )
    } else {
        SummaryIntent.PromoResult.Failure("Invalid promo code")
    }
}

fun placeOrder(
    orderRepository: OrderRepository,
    cartRepository: CartRepository,
    userRepository: UserRepository,
) = sideEffect<SummaryUiState, SummaryIntent> { state, _ ->
    if (!state.canPlaceOrder) return@sideEffect null

    try {
        val user = userRepository.getCurrentUser().firstOrNull()
            ?: return@sideEffect SummaryIntent.PlaceOrderResult.Failure("Please login to place order")

        val order = Order(
            id = "",
            userId = user.id,
            items = state.items.map { item ->
                OrderItem(
                    productId = item.productId,
                    productTitle = item.title,
                    productImageUrl = item.imageUrl,
                    quantity = item.quantity,
                    unitPrice = item.unitPrice.removePrefix("$").toDouble(),
                )
            },
            status = OrderStatus.PENDING,
            shippingAddress = state.shippingAddress!!.address,
            deliveryMethod = state.deliveryMethod,
            paymentMethodId = state.paymentMethod!!.paymentMethod.id,
            subtotal = state.subtotal.removePrefix("$").toDouble(),
            shippingCost = state.shipping.removePrefix("$").toDouble(),
            tax = state.tax.removePrefix("$").toDouble(),
            discount = state.discount.removePrefix("-$").toDoubleOrNull() ?: 0.0,
            total = state.total.removePrefix("$").toDouble(),
            createdAt = System.currentTimeMillis(),
            estimatedDelivery = System.currentTimeMillis() + when (state.deliveryMethod) {
                DeliveryMethod.STANDARD -> 7 * 24 * 60 * 60 * 1000L
                DeliveryMethod.EXPRESS -> 2 * 24 * 60 * 60 * 1000L
                DeliveryMethod.STORE_PICKUP -> 2 * 60 * 60 * 1000L
            },
            deliveredAt = null,
        )

        val createdOrder = orderRepository.createOrder(order)
        cartRepository.clearCart()

        SummaryIntent.PlaceOrderResult.Success(createdOrder.id)
    } catch (e: Exception) {
        SummaryIntent.PlaceOrderResult.Failure(
            message = e.message ?: "Failed to place order"
        )
    }
}
