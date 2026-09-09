package com.buildkt.pricetrack.feature.supermarketform

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class SupermarketFormUiState(
    val name: String = "",
    val logoUri: String = "",
    val mapsLink: String = "",
    val nameError: String? = null,
    val mapsLinkError: String? = null,
    val editingSupermarketId: String? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isSupermarketSaved: Boolean? = null,
    val error: AppError? = null,
) {
    val isFormValid: Boolean
        get() = nameError == null &&
            mapsLinkError == null &&
            name.isNotBlank() &&
            mapsLink.isNotBlank()
}
