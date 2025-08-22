package com.fabrik.form.address

import com.fabrik.mvi.SideEffectHandler
import kotlinx.coroutines.delay

val addressSideEffectHandler = object : SideEffectHandler<AddressUiState, AddressIntent, AddressSideEffect> {

    override suspend fun handle(state: AddressUiState, effect: AddressSideEffect, onNewIntent: (AddressIntent) -> Unit) {
        when (effect) {
            AddressSideEffect.ValidateAddress -> {
                val nameError = if (state.name.isBlank()) "Name is required" else null
                val streetError = if (state.street.isBlank()) "Street is required" else null
                val cityError = if (state.city.isBlank()) "City is required" else null
                val zipError = if (state.zip.isBlank()) "Zip code is required" else null
                val countryError = if (state.country.isBlank()) "Country is required" else null

                if (listOf(nameError, streetError, cityError, zipError, countryError).any { it != null }) {
                    onNewIntent(AddressIntent.ValidationFailed(nameError, streetError, cityError, zipError, countryError))
                } else {
                    onNewIntent(AddressIntent.SaveStarted)
                    delay(1500)
                    if (state.zip == "00000") {
                        onNewIntent(AddressIntent.SaveError("Invalid ZIP"))
                    } else {
                        onNewIntent(AddressIntent.SaveSuccess)
                    }
                }
            }
        }
    }
}
