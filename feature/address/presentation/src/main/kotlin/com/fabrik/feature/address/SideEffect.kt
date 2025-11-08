package com.fabrik.feature.address

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<AddressUiState, AddressIntent> { null }

val ValidateCity = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.city.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CityValidationError(error = error)
}

val ValidateCounty = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.country.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.CountryValidationError(error = error)
}

val ValidateStreet = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.street.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.StreetValidationError(error = error)
}

val ValidateZipCode = SideEffect<AddressUiState, AddressIntent> { state ->
    val error = if (state.zip.isBlank()) "Street is required" else null

    if (error == null) null
    else AddressIntent.ZipValidationError(error = error)
}
