
package com.fabrik.form.address

data class AddressUiState(
    val name: String = "",
    val street: String = "",
    val city: String = "",
    val zip: String = "",
    val country: String = "",
    val nameError: String? = null,
    val streetError: String? = null,
    val cityError: String? = null,
    val zipError: String? = null,
    val countryError: String? = null,
    val isLoading: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveErrorMessage: String? = null
)
