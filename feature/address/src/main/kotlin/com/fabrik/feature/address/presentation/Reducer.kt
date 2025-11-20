package com.fabrik.feature.address.presentation

import com.fabrik.mvi.Reducer

class AddressReducer(private val sideEffects: AddressSideEffects): Reducer<AddressUiState, AddressIntent>() {

    override fun AddressUiState.reduce(intent: AddressIntent) = when (intent) {
        is AddressIntent.StreetChanged -> copy(
            street = intent.value, streetError = null
        )
        is AddressIntent.StreetValidationError -> copy(
            streetError = intent.error
        )
        is AddressIntent.CityValidationError -> copy(
            cityError = intent.error
        )
        is AddressIntent.CityChanged -> copy(
            city = intent.value, cityError = null
        )
        is AddressIntent.CountryChanged -> copy(
            country = intent.value, countryError = null
        )
        is AddressIntent.CountryValidationError -> copy(
            countryError = intent.error
        )
        is AddressIntent.ZipChanged -> copy(
            zip = intent.value, zipError = null
        )
        is AddressIntent.ZipValidationError -> copy(
            zipError = intent.error
        )
        is AddressIntent.SaveAddress -> copy(
            isLoading = true
        )
        is AddressIntent.AddressSaved -> copy(
            isLoading = false
        )
        is AddressIntent.AddressSaveError -> copy(
            isLoading = false, saveErrorMessage = intent.error
        )
    }

    override fun sideEffect(state: AddressUiState, intent: AddressIntent) = when (intent) {
        is AddressIntent.CityChanged -> sideEffects.validateCity
        is AddressIntent.CountryChanged -> sideEffects.validateCountry
        is AddressIntent.StreetChanged -> sideEffects.validateStreet
        is AddressIntent.ZipChanged -> sideEffects.validateZipCode
        is AddressIntent.SaveAddress -> sideEffects.saveAddress
        is AddressIntent.AddressSaved -> sideEffects.addressSaved
        else -> null
    }
}
