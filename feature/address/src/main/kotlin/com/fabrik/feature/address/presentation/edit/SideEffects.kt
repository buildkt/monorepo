package com.fabrik.feature.address.presentation.edit

import androidx.compose.runtime.SideEffect
import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.mvi.sideEffect

/**
 * A side effect to validate the street field.
 * In a real app, this could check for minimum length or specific patterns.
 */
val editAddressValidateStreet =
    sideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
        val error =
            when {
                state.street.isBlank() -> "Street name cannot be empty."
                state.street.length < 3 -> "Street name must be at least 3 characters."
                else -> null
            }
        EditAddressIntent.StreetValidationError(error = error)
    }

/**
 * A side effect to validate the city field.
 */
val editAddressValidateCity =
    sideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
        val error =
            when {
                state.city.isBlank() -> "City cannot be empty."
                state.city.length < 2 -> "City name seems too short."
                else -> null
            }
        EditAddressIntent.CityValidationError(error = error)
    }

/**
 * A side effect to validate the ZIP code field.
 * This validation is still basic but provides a better structure for a real implementation
 * which would likely use a country-specific regex.
 */
val editAddressValidateZip =
    sideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
        val error =
            when {
                state.zip.isBlank() -> "ZIP code cannot be empty."
                state.zip.any { it.isLetter() } && state.zip.any { it.isDigit() }.not() -> "Invalid ZIP code format."
                state.zip.length < 4 -> "ZIP code seems too short."
                else -> null
            }
        EditAddressIntent.ZipValidationError(error = error)
    }

/**
 * A side effect to validate the country field.
 */
val editAddressValidateCountry =
    sideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
        val error = if (state.country.isBlank()) "Country cannot be empty." else null
        EditAddressIntent.CountryValidationError(error = error)
    }

/**
 * A simulated side effect for saving the address.
 * It introduces a delay to mimic a network request and can return a success or error result.
 */
fun editAddress(repository: AddressRepository) =
    sideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
        try {
            if (state.addressId == null) {
                repository.insertAddress(street = state.street, city = state.city, zip = state.zip, country = state.country)
            } else {
                val address =
                    Address(id = state.addressId, street = state.street, city = state.city, zip = state.zip, country = state.country)
                repository.updateAddress(address)
            }
            EditAddressIntent.EditAddressResult.Success
        } catch (_: Exception) {
            EditAddressIntent.EditAddressResult.Failure("A network error occurred. Please try again.")
        }
    }

fun loadAddress(repository: AddressRepository) =
    sideEffect<EditAddressUiState, EditAddressIntent> { _, intent ->
        try {
            val addressId = (intent as EditAddressIntent.LoadAddress).addressId
            val address = repository.obtainAddress(addressId)
            EditAddressIntent.LoadAddressResult.Success(address = address!!)
        } catch (e: Exception) {
            EditAddressIntent.LoadAddressResult.Failure("Could not find the requested address.")
        }
    }

fun deleteAddress(
    repository: AddressRepository,
) = SideEffect<EditAddressUiState, EditAddressIntent> { state, intent ->
    try {
        intent as EditAddressIntent.DeleteClicked
        repository.delete(addressId = state.addressId)
        EditAddressIntent.DeleteResult.Success
    } catch (e: Exception) {
        Timber.e(e, "Failed to delete address")
        EditAddressIntent.DeleteResult.Failure("Failed to delete address")
    }
}

fun revertDelete(
    repository: AddressRepository,
) = SideEffect<EditAddressUiState, EditAddressIntent> { state, _ ->
    try {
        // Use the temporarily stored address from the state
        state.deletedAddress?.let {
            repository.save(it)
            EditAddressIntent.RevertDeleteResult.Success
        } ?: EditAddressIntent.RevertDeleteResult.Failure("Could not find address to revert")
    } catch (e: Exception) {
        Timber.e(e, "Failed to revert address deletion")
        EditAddressIntent.RevertDeleteResult.Failure("Failed to revert deletion")
    }
}