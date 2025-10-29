package com.fabrik.form.address.presentation

import com.fabrik.form.address.domain.SaveAddressUseCase
import com.fabrik.mvi.PopNavigationSideEffect
import com.fabrik.mvi.Reducer
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class AddressReducer @AssistedInject constructor(
    @Assisted private val saveAddressUseCase: SaveAddressUseCase
): Reducer<AddressUiState, AddressIntent>() {

    override fun AddressUiState.reduce(intent: AddressIntent) = when (intent) {
        is AddressIntent.StreetChanged -> copy(street = intent.value, streetError = null)
        is AddressIntent.StreetChangedValidationError -> copy(streetError = intent.error)
        is AddressIntent.CityChangedValidationError -> copy(cityError = intent.error)
        is AddressIntent.CityChanged -> copy(city = intent.value, cityError = null)
        is AddressIntent.CountryChanged -> copy(country = intent.value, countryError = null)
        is AddressIntent.CountryValidationError -> copy(countryError = intent.error)
        is AddressIntent.ZipChanged -> copy(zip = intent.value, zipError = null)
        is AddressIntent.ZipChangedValidationError -> copy(zipError = intent.error)
        is AddressIntent.Submit -> copy(isLoading = true)
        is AddressIntent.Saved -> copy(isLoading = false)
        is AddressIntent.SaveFailed -> copy(isLoading = false, saveErrorMessage = intent.error)
    }

    override fun sideEffect(state: AddressUiState, intent: AddressIntent) = when (intent) {
        is AddressIntent.CityChanged -> ValidateCity
        is AddressIntent.CountryChanged -> ValidateCounty
        is AddressIntent.StreetChanged -> ValidateStreet
        is AddressIntent.ZipChanged -> ValidateZipCode
        is AddressIntent.Submit -> saveAddress(saveAddressUseCase = saveAddressUseCase)
        is AddressIntent.Saved -> PopNavigationSideEffect()
        else -> null
    }

    @AssistedFactory interface Factory {
        fun create(saveAddressUseCase: SaveAddressUseCase): AddressReducer
    }
}
