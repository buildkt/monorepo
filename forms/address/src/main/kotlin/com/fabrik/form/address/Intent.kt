
package com.fabrik.form.address

sealed interface AddressIntent {
    data class NameChanged(val value: String) : AddressIntent
    data class StreetChanged(val value: String) : AddressIntent
    data class CityChanged(val value: String) : AddressIntent
    data class ZipChanged(val value: String) : AddressIntent
    data class CountryChanged(val value: String) : AddressIntent

    object SubmitClicked : AddressIntent

    data class ValidationFailed(
        val nameError: String?,
        val streetError: String?,
        val cityError: String?,
        val zipError: String?,
        val countryError: String?
    ) : AddressIntent

    object ValidationSucceeded : AddressIntent
    object SaveSuccess : AddressIntent
    data class SaveError(val message: String) : AddressIntent
}
