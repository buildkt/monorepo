package com.fabrik.form.address.presentation

import com.fabrik.form.address.domain.SaveAddressUseCase
import com.fabrik.mvi.SideEffect

fun saveAddress(saveAddressUseCase: SaveAddressUseCase) = SideEffect<AddressUiState, AddressIntent> { state ->
    val saveAddressSucceeded = saveAddressUseCase(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country,
    )

    if (saveAddressSucceeded) AddressIntent.Saved
    else AddressIntent.SaveFailed(error = "Invalid ZIP")
}

val ValidateCity = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.city.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CityChangedValidationError(error = error)
}

val ValidateCounty = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.country.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CountryValidationError(error = error)
}

val ValidateStreet = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.street.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.StreetChangedValidationError(error = error)
}

val ValidateZipCode = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.zip.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.ZipChangedValidationError(error = error)
}
