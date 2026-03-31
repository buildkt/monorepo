package com.buildkt.feature.checkout

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val restaurantName: String = "",
    val restaurantLogoUrl: String = "",
    val restaurantItemCount: Int = 0,
    val deliveryAddress: String = "",
    val phoneNumber: String = "",
    val deliveryTime: String = "",
    val subtotal: String = "",
    val marketplaceFee: String = "",
    val total: String = "",
    val paymentMethod: String = "",
    val paymentMethodLogoUrl: String = ""
)
