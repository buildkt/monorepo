package com.fabrik.feature.address.presentation

import com.fabrik.mvi.OneShotSideEffect

val ValidateCity = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = if (state.city.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CityValidationError(error = error)
}

val ValidateCounty = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = if (state.country.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CountryValidationError(error = error)
}

val ValidateStreet = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = if (state.street.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.StreetValidationError(error = error)
}

val ValidateZipCode = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = if (state.zip.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.ZipValidationError(error = error)
}
