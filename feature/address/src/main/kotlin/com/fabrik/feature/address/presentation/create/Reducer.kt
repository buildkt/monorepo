package com.fabrik.feature.address.presentation.create

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect

class AddressReducer(private val sideEffects: AddressSideEffects) : Reducer<AddressUiState, AddressIntent>() {

    override fun AddressUiState.reduce(intent: AddressIntent): AddressUiState = when (intent) {
        is AddressIntent.BackClicked -> this

        is AddressIntent.StreetChanged -> copy(street = intent.value)
        is AddressIntent.CityChanged -> copy(city = intent.value)
        is AddressIntent.ZipChanged -> copy(zip = intent.value)
        is AddressIntent.CountryChanged -> copy(country = intent.value)

        // Update error states from validation results
        is AddressIntent.StreetValidationError -> copy(streetError = intent.error)
        is AddressIntent.CityValidationError -> copy(cityError = intent.error)
        is AddressIntent.ZipValidationError -> copy(zipError = intent.error)
        is AddressIntent.CountryValidationError -> copy(countryError = intent.error)

        // Handle save action and results
        is AddressIntent.SaveAddress -> copy(isLoading = true, saveErrorMessage = null)
        is AddressIntent.SaveAddressResult.Success -> copy(isLoading = false)
        is AddressIntent.SaveAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)
    }

    override fun sideEffect(state: AddressUiState, intent: AddressIntent) = when (intent) {
        is AddressIntent.BackClicked -> navigationSideEffect(event = NavigationEvent.PopBack)
        is AddressIntent.StreetChanged -> sideEffects.validateStreet
        is AddressIntent.CityChanged -> sideEffects.validateCity
        is AddressIntent.ZipChanged -> sideEffects.validateZipCode
        is AddressIntent.CountryChanged -> sideEffects.validateCountry
        is AddressIntent.SaveAddress -> sideEffects.saveAddress
        is AddressIntent.SaveAddressResult.Success -> sideEffects.addressSaved
        else -> null
    }
}
