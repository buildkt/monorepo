package com.buildkt.feature.billinginfo.presentation

data class BuyerInfoUiState(
    val firstName: String = "",
    val lastName: String = "",
    val isLoading: Boolean = false,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
)
