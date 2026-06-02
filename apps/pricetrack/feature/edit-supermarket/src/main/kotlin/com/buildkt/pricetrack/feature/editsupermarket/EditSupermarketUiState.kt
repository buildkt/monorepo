package com.buildkt.pricetrack.feature.editsupermarket

import androidx.compose.runtime.Immutable

@Immutable
data class EditSupermarketUiState(
    val name: String = "",
    val logoUri: String = "",
    val mapsLink: String = "",
    val nameError: String? = null,
    val mapsLinkError: String? = null,
    val editingSupermarketId: String? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val isFormValid: Boolean
        get() = nameError == null && mapsLinkError == null &&
            name.isNotBlank() && mapsLink.isNotBlank()
}
