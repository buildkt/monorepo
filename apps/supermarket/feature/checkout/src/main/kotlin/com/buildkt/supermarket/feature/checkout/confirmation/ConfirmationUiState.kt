package com.buildkt.supermarket.feature.checkout.confirmation

import androidx.compose.runtime.Immutable

@Immutable
data class ConfirmationUiState(
    val orderId: String = "",
    val orderNumber: String = "",
    val estimatedDelivery: String = "",
    val total: String = "",
)
