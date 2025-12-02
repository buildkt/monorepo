package com.buildkt.feature.address.presentation.create

import com.buildkt.mvi.WithSideEffect

sealed interface CreateAddressIntent {
    // Pane actions
    @WithSideEffect
    data object BackClicked : CreateAddressIntent

    // Input has changed
    @WithSideEffect
    data class StreetChanged(
        val value: String,
    ) : CreateAddressIntent

    @WithSideEffect
    data class CityChanged(
        val value: String,
    ) : CreateAddressIntent

    @WithSideEffect
    data class ZipChanged(
        val value: String,
    ) : CreateAddressIntent

    @WithSideEffect
    data class CountryChanged(
        val value: String,
    ) : CreateAddressIntent

    // Validation results
    data class StreetValidationError(
        val error: String?,
    ) : CreateAddressIntent

    data class CityValidationError(
        val error: String?,
    ) : CreateAddressIntent

    data class ZipValidationError(
        val error: String?,
    ) : CreateAddressIntent

    data class CountryValidationError(
        val error: String?,
    ) : CreateAddressIntent

    // Save action and results
    @WithSideEffect
    data object SaveAddress : CreateAddressIntent

    sealed interface SaveAddressResult : CreateAddressIntent {
        @WithSideEffect
        data object Success : SaveAddressResult

        @WithSideEffect
        data class Failure(
            val message: String,
        ) : SaveAddressResult
    }
}
