package com.buildkt.electronics.feature.checkout

import androidx.compose.runtime.Immutable

@Immutable
data class CheckoutUiState(
    val isLoading: Boolean = true,
    val productName: String = "",
    val productImageUrl: String = "",
    val productPrice: String = "",
    val deliveryAddress: String = "",
    val phoneNumber: String = "",
    val deliveryTime: String = "",
    val subtotal: String = "",
    val serviceFee: String = "",
    val total: String = "",
    val paymentMethod: String = "",
    val isOrderPlaced: Boolean = false,
    val error: String? = null,
)
