package com.fabrik.feature.address.presentation.edit

import androidx.compose.runtime.Immutable
import com.fabrik.feature.address.domain.Address

@Immutable
data class EditAddressUiState(
    val addressId: Long? = null,
    val street: String = "",
    val city: String = "",
    val zip: String = "",
    val country: String = "",
    val streetError: String? = null,
    val cityError: String? = null,
    val zipError: String? = null,
    val countryError: String? = null,
    val isLoading: Boolean = false,
    val saveEnabled: Boolean = false,
    val isSaving: Boolean = false,
    val saveErrorMessage: String? = null, val isDeleting: Boolean = false,
    val deletedAddress: Address? = null,
) {

    val isProcessing: Boolean
        get() = isSaving || isDeleting

    val isFormValid: Boolean
        get() =
            street.isNotBlank() &&
                city.isNotBlank() &&
                zip.isNotBlank() &&
                country.isNotBlank() &&
                streetError == null &&
                cityError == null &&
                zipError == null &&
                countryError == null
}
