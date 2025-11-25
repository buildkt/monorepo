package com.fabrik.feature.address.presentation.create

import com.fabrik.feature.address.domain.Address
import com.fabrik.mvi.WithSideEffect

sealed interface AddressIntent {

    @WithSideEffect
    data object BackSelected : AddressIntent

    // Load existing address
    @WithSideEffect
    data class LoadAddress(val addressId: Long) : AddressIntent
    sealed interface LoadAddressResult : AddressIntent {
        @WithSideEffect
        data class Success(val address: Address) : LoadAddressResult
        @WithSideEffect
        data class Failure(val message: String) : LoadAddressResult
    }

    // Input has changed
    @WithSideEffect
    data class StreetChanged(val value: String) : AddressIntent
    @WithSideEffect
    data class CityChanged(val value: String) : AddressIntent
    @WithSideEffect
    data class ZipChanged(val value: String) : AddressIntent
    @WithSideEffect
    data class CountryChanged(val value: String) : AddressIntent

    // Validation results
    data class StreetValidationError(val error: String?) : AddressIntent
    data class CityValidationError(val error: String?) : AddressIntent
    data class ZipValidationError(val error: String?) : AddressIntent
    data class CountryValidationError(val error: String?) : AddressIntent

    // Save action and results
    @WithSideEffect
    data object SaveAddress : AddressIntent
    sealed interface SaveAddressResult : AddressIntent {
        @WithSideEffect
        data object Success : SaveAddressResult
        @WithSideEffect
        data class Failure(val message: String) : SaveAddressResult
    }
}
