package com.fabrik.form.address

import com.fabrik.mvi.Reducer

class AddressReducer: Reducer<AddressUiState, AddressIntent>() {

    override fun AddressUiState.reduce(intent: AddressIntent) = when (intent) {
        is AddressIntent.NameChanged -> copy(name = intent.value, nameError = null)
        is AddressIntent.StreetChanged -> copy(street = intent.value, streetError = null)
        is AddressIntent.CityChanged -> copy(city = intent.value, cityError = null)
        is AddressIntent.ZipChanged -> copy(zip = intent.value, zipError = null)
        is AddressIntent.CountryChanged -> copy(country = intent.value, countryError = null)
        is AddressIntent.ValidationFailed -> copy(
                nameError = intent.nameError,
                streetError = intent.streetError,
                cityError = intent.cityError,
                zipError = intent.zipError,
                countryError = intent.countryError
            )
        is AddressIntent.ValidationSucceeded -> copy(isLoading = true, saveErrorMessage = null)
        AddressIntent.SubmitClicked -> copy(isLoading = true)
        is AddressIntent.SaveSuccess -> copy(isLoading = false, saveSuccess = true)
        is AddressIntent.SaveError -> copy(isLoading = false, saveErrorMessage = intent.message)
    }

    override fun sideEffect(state: AddressUiState, intent: AddressIntent) = when (intent) {
        is AddressIntent.NameChanged -> ValidateAddress
        is AddressIntent.StreetChanged -> ValidateAddress
        is AddressIntent.CityChanged -> ValidateAddress
        is AddressIntent.ZipChanged -> ValidateAddress
        is AddressIntent.CountryChanged -> ValidateAddress
        is AddressIntent.ValidationFailed -> null
        is AddressIntent.ValidationSucceeded -> null
        AddressIntent.SubmitClicked -> SaveAddress
        is AddressIntent.SaveSuccess -> null
        is AddressIntent.SaveError -> null
    }
}
