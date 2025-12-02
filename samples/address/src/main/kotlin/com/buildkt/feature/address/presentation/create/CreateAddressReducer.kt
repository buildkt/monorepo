package com.buildkt.feature.address.presentation.create

import com.buildkt.mvi.Reducer

class CreateAddressReducer : Reducer<CreateAddressUiState, CreateAddressIntent>() {
    override fun CreateAddressUiState.reduce(intent: CreateAddressIntent): CreateAddressUiState =
        when (intent) {
            is CreateAddressIntent.BackClicked -> this

            is CreateAddressIntent.StreetChanged -> copy(street = intent.value)
            is CreateAddressIntent.CityChanged -> copy(city = intent.value)
            is CreateAddressIntent.ZipChanged -> copy(zip = intent.value)
            is CreateAddressIntent.CountryChanged -> copy(country = intent.value)

            is CreateAddressIntent.StreetValidationError -> copy(streetError = intent.error)
            is CreateAddressIntent.CityValidationError -> copy(cityError = intent.error)
            is CreateAddressIntent.ZipValidationError -> copy(zipError = intent.error)
            is CreateAddressIntent.CountryValidationError -> copy(countryError = intent.error)

            is CreateAddressIntent.SaveAddress -> copy(isLoading = true, saveErrorMessage = null)
            is CreateAddressIntent.SaveAddressResult.Success -> copy(isLoading = false)
            is CreateAddressIntent.SaveAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)
        }
}
