package com.fabrik.form.address

import com.fabrik.mvi.Reducer

val addressReducer = Reducer<AddressUiState, AddressIntent, AddressSideEffect> { state, intent, throwSideEffect ->
    when (intent) {
        is AddressIntent.NameChanged -> state.copy(name = intent.value, nameError = null)
        is AddressIntent.StreetChanged -> state.copy(street = intent.value, streetError = null)
        is AddressIntent.CityChanged -> state.copy(city = intent.value, cityError = null)
        is AddressIntent.ZipChanged -> state.copy(zip = intent.value, zipError = null)
        is AddressIntent.CountryChanged -> state.copy(country = intent.value, countryError = null)
        is AddressIntent.ValidationFailed -> state.copy(
            nameError = intent.nameError,
            streetError = intent.streetError,
            cityError = intent.cityError,
            zipError = intent.zipError,
            countryError = intent.countryError
        )
        is AddressIntent.SaveStarted -> state.copy(isLoading = true, saveErrorMessage = null)
        is AddressIntent.SaveSuccess -> state.copy(isLoading = false, saveSuccess = true)
        is AddressIntent.SaveError -> state.copy(isLoading = false, saveErrorMessage = intent.message)
        else -> state
    }
}
