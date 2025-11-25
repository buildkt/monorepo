package com.fabrik.feature.address.presentation.create

import com.fabrik.mvi.Reducer

class AddressReducer : Reducer<AddressUiState, AddressIntent>() {

    override fun AddressUiState.reduce(intent: AddressIntent): AddressUiState = when (intent) {
        is AddressIntent.LoadAddress -> copy(isLoading = true, addressId = intent.addressId)
        is AddressIntent.LoadAddressResult.Success -> copy(isLoading = false, street = intent.address.street, city = intent.address.city, zip = intent.address.zip, country = intent.address.country)
        is AddressIntent.LoadAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)

        is AddressIntent.StreetChanged -> copy(street = intent.value)
        is AddressIntent.CityChanged -> copy(city = intent.value)
        is AddressIntent.ZipChanged -> copy(zip = intent.value)
        is AddressIntent.CountryChanged -> copy(country = intent.value)

        is AddressIntent.StreetValidationError -> copy(streetError = intent.error)
        is AddressIntent.CityValidationError -> copy(cityError = intent.error)
        is AddressIntent.ZipValidationError -> copy(zipError = intent.error)
        is AddressIntent.CountryValidationError -> copy(countryError = intent.error)

        is AddressIntent.SaveAddress -> copy(isLoading = true, saveErrorMessage = null)
        is AddressIntent.SaveAddressResult.Success -> copy(isLoading = false)
        is AddressIntent.SaveAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)
        is AddressIntent.BackSelected -> this
    }
}
