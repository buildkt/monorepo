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

    if (saveAddressSucceeded) AddressIntent.AddressSaved
    else AddressIntent.AddressSaveError(error = "Invalid ZIP")
}

val validateCity = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.city.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CityValidationError(error = error)
}

val validateCounty = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.country.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CountryValidationError(error = error)
}

val validateStreet = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.street.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.StreetValidationError(error = error)
}

val validateZipCode = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.zip.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.ZipValidationError(error = error)
}
