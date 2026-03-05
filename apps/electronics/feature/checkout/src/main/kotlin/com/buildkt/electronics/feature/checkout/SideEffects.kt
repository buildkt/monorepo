package com.buildkt.electronics.feature.checkout

import com.buildkt.electronics.domain.Order
import com.buildkt.electronics.domain.OrderStatus
import com.buildkt.electronics.domain.repository.OrderRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect
import java.text.NumberFormat
import java.util.Locale

fun loadCheckoutData(
    productRepository: ProductRepository,
    userRepository: UserRepository,
) = sideEffect<CheckoutUiState, CheckoutIntent> { _, intent ->
    val productId = (intent as CheckoutIntent.LoadCheckoutInfo).productId

    try {
        val product = productRepository.getById(productId)
            ?: return@sideEffect CheckoutIntent.CheckoutInfoLoadFailed

        val currentUser = userRepository.getCurrentUser()

        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        val serviceFee = product.price * 0.05
        val total = product.price + serviceFee

        val uiState = CheckoutUiState(
            isLoading = false,
            productName = product.name,
            productImageUrl = product.imageUrl,
            productPrice = formatter.format(product.price),
            deliveryAddress = "123 Main Street",
            phoneNumber = currentUser?.let { "+1 234 567 8900" } ?: "Add phone number",
            deliveryTime = "2-3 Business Days",
            subtotal = formatter.format(product.price),
            serviceFee = formatter.format(serviceFee),
            total = formatter.format(total),
            paymentMethod = "Credit Card",
        )
        CheckoutIntent.CheckoutInfoLoaded(uiState)
    } catch (e: Exception) {
        CheckoutIntent.CheckoutInfoLoadFailed
    }
}

fun placeOrder(
    productRepository: ProductRepository,
    orderRepository: OrderRepository,
    userRepository: UserRepository,
    productId: String,
) = sideEffect<CheckoutUiState, CheckoutIntent> { state, _ ->
    try {
        val currentUser = userRepository.getCurrentUser()
            ?: return@sideEffect CheckoutIntent.PlaceOrderResult.Failure("Please log in to place an order")

        val product = productRepository.getById(productId)
            ?: return@sideEffect CheckoutIntent.PlaceOrderResult.Failure("Product not found")

        val order = Order(
            id = "",
            productId = product.id,
            productName = product.name,
            productImageUrl = product.imageUrl,
            productPrice = product.price,
            buyerId = currentUser.id,
            sellerId = product.sellerId,
            status = OrderStatus.PENDING,
            createdAtMillis = System.currentTimeMillis(),
        )

        orderRepository.create(order)
        CheckoutIntent.PlaceOrderResult.Success
    } catch (e: Exception) {
        CheckoutIntent.PlaceOrderResult.Failure(e.message ?: "Failed to place order")
    }
}
