package com.fabrik.form.billinginfo.presentation

data class BillingInfoUiState(
    val firstName: String = "",
    val lastName: String = "",
    val isLoading: Boolean = false,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
)
