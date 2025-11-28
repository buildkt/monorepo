package com.fabrik.feature.address.presentation.edit

import com.fabrik.mvi.Reducer

class EditAddressReducer : Reducer<EditAddressUiState, EditAddressIntent>() {

    override fun EditAddressUiState.reduce(intent: EditAddressIntent): EditAddressUiState = when (intent) {
        is EditAddressIntent.LoadAddress -> copy(isLoading = true, addressId = intent.addressId)
        is EditAddressIntent.LoadAddressResult.Success ->
            copy(
                isLoading = false,
                street = intent.address.street,
                city = intent.address.city,
                zip = intent.address.zip,
                country = intent.address.country,)
        is EditAddressIntent.LoadAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)

        is EditAddressIntent.StreetChanged -> copy(street = intent.value)
        is EditAddressIntent.CityChanged -> copy(city = intent.value)
        is EditAddressIntent.ZipChanged -> copy(zip = intent.value)
        is EditAddressIntent.CountryChanged -> copy(country = intent.value)

        is EditAddressIntent.StreetValidationError -> copy(streetError = intent.error)
        is EditAddressIntent.CityValidationError -> copy(cityError = intent.error)
        is EditAddressIntent.ZipValidationError -> copy(zipError = intent.error)
        is EditAddressIntent.CountryValidationError -> copy(countryError = intent.error)

        is EditAddressIntent.EditAddress -> copy(isLoading = true, saveErrorMessage = null)
        is EditAddressIntent.EditAddressResult.Success -> copy(isLoading = false)
        is EditAddressIntent.EditAddressResult.Failure -> copy(isLoading = false, saveErrorMessage = intent.message)
        is EditAddressIntent.BackClicked -> this

        is EditAddressIntent.DeleteClicked -> copy(isDeleting = true, deletedAddress = toAddress())
        is EditAddressIntent.DeleteResult.Failure -> copy(isDeleting = false)
        is EditAddressIntent.DeleteResult.Success -> this
        is EditAddressIntent.RevertDeleteClicked -> this
        is EditAddressIntent.RevertDeleteResult.Success -> copy(deletedAddress = null)
        is EditAddressIntent.RevertDeleteResult.Failure -> copy(deletedAddress = null)
    }
}
