package com.fabrik.feature.address.presentation.create

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffect

class AddressReducer(private val sideEffects: AddressSideEffects) : Reducer<AddressUiState, AddressIntent>() {

    override fun sideEffect(state: AddressUiState, intent: AddressIntent): SideEffect<AddressUiState, AddressIntent>? {
        return when (intent) {
            is AddressIntent.BackSelected -> sideEffects.onBackClicked
            is AddressIntent.StreetChanged -> sideEffects.validateStreet
            is AddressIntent.CityChanged -> sideEffects.validateCity
            is AddressIntent.ZipChanged -> sideEffects.validateZip
            is AddressIntent.CountryChanged -> sideEffects.validateCountry
            is AddressIntent.SaveAddress -> sideEffects.saveAddress
            is AddressIntent.SaveAddressResult.Success -> sideEffects.onSaveSuccess
            is AddressIntent.LoadAddress -> sideEffects.loadAddress
            else -> null
        }
    }

    override fun AddressUiState.reduce(intent: AddressIntent): AddressUiState {
        return when (intent) {
            is AddressIntent.LoadAddress -> copy(isLoading = true, addressId = intent.addressId)
            is AddressIntent.LoadAddressResult.Success -> {
                val address = intent.address
                copy(
                    isLoading = false,
                    street = address.street,
                    city = address.city,
                    zip = address.zip,
                    country = address.country,
                )
            }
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
}
