package com.fabrik.form.address

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

val AddressReducer = Reducer<AddressUiState, AddressIntent> { state, intent ->
    when (intent) {
        is AddressIntent.NameChanged -> state
            .copy(name = intent.value, nameError = null)
            .toReducerResult(sideEffect = ValidateAddress)

        is AddressIntent.StreetChanged -> state
            .copy(street = intent.value, streetError = null)
            .toReducerResult(sideEffect = ValidateAddress)

        is AddressIntent.CityChanged -> state
            .copy(city = intent.value, cityError = null)
            .toReducerResult(sideEffect = ValidateAddress)

        is AddressIntent.ZipChanged -> state
            .copy(zip = intent.value, zipError = null)
            .toReducerResult(sideEffect = ValidateAddress)

        is AddressIntent.CountryChanged -> state
            .copy(country = intent.value, countryError = null)
            .toReducerResult(sideEffect = ValidateAddress)

        is AddressIntent.ValidationFailed -> state
            .copy(
                nameError = intent.nameError,
                streetError = intent.streetError,
                cityError = intent.cityError,
                zipError = intent.zipError,
                countryError = intent.countryError
            )
            .toReducerResult()

        is AddressIntent.ValidationSucceeded -> state
            .copy(isLoading = true, saveErrorMessage = null)
            .toReducerResult()

        AddressIntent.SubmitClicked -> state.copy(isLoading = true)
            .toReducerResult(sideEffect = SaveAddress)

        is AddressIntent.SaveSuccess -> state
            .copy(isLoading = false, saveSuccess = true)
            .toReducerResult()

        is AddressIntent.SaveError -> state
            .copy(isLoading = false, saveErrorMessage = intent.message)
            .toReducerResult()
    }
}
