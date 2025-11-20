package com.fabrik.feature.address.presentation

sealed interface AddressIntent {

    data class StreetChanged(val value: String) : AddressIntent
    data class StreetValidationError(val error: String?) : AddressIntent

    data class CityChanged(val value: String) : AddressIntent
    data class CityValidationError(val error: String?) : AddressIntent

    data class ZipChanged(val value: String) : AddressIntent
    data class ZipValidationError(val error: String?) : AddressIntent

    data class CountryChanged(val value: String) : AddressIntent
    data class CountryValidationError(val error: String?) : AddressIntent

    object SaveAddress : AddressIntent
    object AddressSaved : AddressIntent
    data class AddressSaveError(val error: String) : AddressIntent
}
