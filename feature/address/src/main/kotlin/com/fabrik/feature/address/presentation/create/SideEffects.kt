package com.fabrik.feature.address.presentation.create

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffects
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.sideEffect
import com.fabrik.mvi.noOpSideEffect

/**
 * A side effect to validate the street field.
 * In a real app, this could check for minimum length or specific patterns.
 */
val ValidateStreet = sideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = when {
        state.street.isBlank() -> "Street name cannot be empty."
        state.street.length < 3 -> "Street name must be at least 3 characters."
        else -> null
    }
    AddressIntent.StreetValidationError(error = error)
}

/**
 * A side effect to validate the city field.
 */
val ValidateCity = sideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = when {
        state.city.isBlank() -> "City cannot be empty."
        state.city.length < 2 -> "City name seems too short."
        else -> null
    }
    AddressIntent.CityValidationError(error = error)
}

/**
 * A side effect to validate the ZIP code field.
 * This validation is still basic but provides a better structure for a real implementation
 * which would likely use a country-specific regex.
 */
val ValidateZip = sideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = when {
        state.zip.isBlank() -> "ZIP code cannot be empty."
        state.zip.any { it.isLetter() } && state.zip.any { it.isDigit() }.not() -> "Invalid ZIP code format."
        state.zip.length < 4 -> "ZIP code seems too short."
        else -> null
    }
    AddressIntent.ZipValidationError(error = error)
}

/**
 * A side effect to validate the country field.
 */
val ValidateCountry = sideEffect<AddressUiState, AddressIntent> { state, _ ->
    val error = if (state.country.isBlank()) "Country cannot be empty." else null
    AddressIntent.CountryValidationError(error = error)
}

/**
 * A simulated side effect for saving the address.
 * It introduces a delay to mimic a network request and can return a success or error result.
 */
fun SaveAddress(repository: AddressRepository) = sideEffect<AddressUiState, AddressIntent> { state, _ ->
    try {
        if (state.addressId == null) {
            repository.insertAddress(street = state.street, city = state.city, zip = state.zip, country = state.country)
        } else {
            val address = Address(id = state.addressId, street = state.street, city = state.city, zip = state.zip, country = state.country)
            repository.updateAddress(address)
        }
        AddressIntent.SaveAddressResult.Success
    } catch (_: Exception) {
        AddressIntent.SaveAddressResult.Failure("A network error occurred. Please try again.")
    }
}

fun LoadAddress(repository: AddressRepository) = sideEffect<AddressUiState, AddressIntent> { _, intent ->
    try {
        val addressId = (intent as AddressIntent.LoadAddress).addressId
        val address = repository.obtainAddress(addressId)
        AddressIntent.LoadAddressResult.Success(address = address!!)

    } catch (e: Exception) {
        AddressIntent.LoadAddressResult.Failure("Could not find the requested address.")
    }
}
