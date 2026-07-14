package com.buildkt.pricetrack.feature.editproduct

import androidx.compose.runtime.Immutable

@Immutable
data class EditProductUiState(
    val nameLocal: String = "",
    val nameDutch: String = "",
    val nameError: String? = null,
    val editingProductId: String? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val isFormValid: Boolean
        get() = nameError == null &&
            (nameLocal.isNotBlank() || nameDutch.isNotBlank())
}
