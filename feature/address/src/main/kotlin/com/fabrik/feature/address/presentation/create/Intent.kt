package com.fabrik.feature.address.presentation.create

import com.fabrik.feature.address.domain.Address

sealed interface AddressIntent {
    data object BackSelected : AddressIntent

    // Load existing address
    data class LoadAddress(val addressId: Long) : AddressIntent
    sealed interface LoadAddressResult : AddressIntent {
        data class Success(val address: Address) : LoadAddressResult
        data class Failure(val message: String) : LoadAddressResult
    }

    // Input has changed
    data class StreetChanged(val value: String) : AddressIntent
    data class CityChanged(val value: String) : AddressIntent
    data class ZipChanged(val value: String) : AddressIntent
    data class CountryChanged(val value: String) : AddressIntent

    // Validation results
    data class StreetValidationError(val error: String?) : AddressIntent
    data class CityValidationError(val error: String?) : AddressIntent
    data class ZipValidationError(val error: String?) : AddressIntent
    data class CountryValidationError(val error: String?) : AddressIntent

    // Save action and results
    data object SaveAddress : AddressIntent

    sealed interface SaveAddressResult : AddressIntent {
        data object Success : SaveAddressResult
        data class Failure(val message: String) : SaveAddressResult
    }
}
