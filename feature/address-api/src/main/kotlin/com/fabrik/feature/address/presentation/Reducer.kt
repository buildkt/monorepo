package com.fabrik.feature.address.presentation

import com.fabrik.feature.address.SavedAddressId
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.mvi.GenerateViewModel
import com.fabrik.mvi.PopNavigationSideEffect
import com.fabrik.mvi.Reducer
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

@GenerateViewModel
class AddressReducer @AssistedInject constructor(
    @Assisted private val saveAddressUseCase: SaveAddressUseCase
): Reducer<AddressUiState, AddressIntent>() {

    @AssistedFactory interface Factory {
        fun create(saveAddressUseCase: SaveAddressUseCase): AddressReducer
    }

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
        is AddressIntent.CityChanged -> validateCity
        is AddressIntent.CountryChanged -> validateCounty
        is AddressIntent.StreetChanged -> validateStreet
        is AddressIntent.ZipChanged -> validateZipCode
        is AddressIntent.SaveAddress -> saveAddress(saveAddressUseCase = saveAddressUseCase)
        is AddressIntent.AddressSaved -> PopNavigationSideEffect(key = SavedAddressId, result = "123") // TODO hardcoded id
        else -> null
    }
}
