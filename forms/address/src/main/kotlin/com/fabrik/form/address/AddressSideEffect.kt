package com.fabrik.form.address

import com.fabrik.form.address.AddressIntent.ValidationSucceeded
import com.fabrik.form.address.AddressIntent.ValidationFailed
import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

val SaveAddress = SideEffect<AddressUiState, AddressIntent> { state ->
    delay(1500)

    if (state.zip == "00000") AddressIntent.SaveError("Invalid ZIP")
    else AddressIntent.SaveSuccess
}

val ValidateAddress = SideEffect<AddressUiState, AddressIntent> { state ->
    val nameError = if (state.name.isBlank()) "Name is required" else null
    val streetError = if (state.street.isBlank()) "Street is required" else null
    val cityError = if (state.city.isBlank()) "City is required" else null
    val zipError = if (state.zip.isBlank()) "Zip code is required" else null
    val countryError = if (state.country.isBlank()) "Country is required" else null

    val isAnyFieldInvalid = listOf(nameError, streetError, cityError, zipError, countryError).any { it != null }

    if (isAnyFieldInvalid) ValidationFailed(nameError, streetError, cityError, zipError, countryError)
    else ValidationSucceeded
}
