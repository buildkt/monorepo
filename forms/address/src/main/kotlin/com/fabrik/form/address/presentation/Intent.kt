package com.fabrik.form.address.presentation

sealed interface AddressIntent {
    data class StreetChanged(val value: String) : AddressIntent
    data class StreetChangedValidationError(val error: String?) : AddressIntent

    data class CityChanged(val value: String) : AddressIntent
    data class CityChangedValidationError(val error: String?) : AddressIntent

    data class ZipChanged(val value: String) : AddressIntent
    data class ZipChangedValidationError(val error: String?) : AddressIntent

    data class CountryChanged(val value: String) : AddressIntent
    data class CountryValidationError(val error: String?) : AddressIntent

    object Submit : AddressIntent
    object Saved : AddressIntent
    data class SaveFailed(val error: String) : AddressIntent
}
