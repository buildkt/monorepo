package com.fabrik.form.billinginfo

data class BillingInfoUiState(
    val firstName: String = "",
    val lastName: String = "",
    val address: String = "",
    val city: String = "",
    val zip: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val zipError: String? = null
)

sealed interface  BillingInfoSideEffect {

    object ValidateBillingInfo: BillingInfoSideEffect

    object SubmitBillingInfo : BillingInfoSideEffect
}