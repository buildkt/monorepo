
package com.fabrik.form.address

import com.fabrik.mvi.Middleware
import kotlinx.coroutines.delay

val addressMiddleware = Middleware<AddressUiState, AddressIntent, AddressIntent> {
    when (it) {
        is AddressIntent.SubmitClicked -> {
            val nameError = if (state.name.isBlank()) "Name is required" else null
            val streetError = if (state.street.isBlank()) "Street is required" else null
            val cityError = if (state.city.isBlank()) "City is required" else null
            val zipError = if (state.zip.isBlank()) "Zip code is required" else null
            val countryError = if (state.country.isBlank()) "Country is required" else null

            if (listOf(nameError, streetError, cityError, zipError, countryError).any { it != null }) {
                dispatch(AddressIntent.ValidationFailed(nameError, streetError, cityError, zipError, countryError))
            } else {
                dispatch(AddressIntent.SaveStarted)
                delay(1500)
                if (state.zip == "00000") {
                    dispatch(AddressIntent.SaveError("Invalid ZIP"))
                } else {
                    dispatch(AddressIntent.SaveSuccess)
                }
            }
        }
        else -> {}
    }
}
