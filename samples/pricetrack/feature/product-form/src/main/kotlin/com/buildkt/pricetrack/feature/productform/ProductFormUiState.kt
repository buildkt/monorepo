package com.buildkt.pricetrack.feature.productform

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class ProductFormUiState(
    val helperText: String = "",

    val name: String = "",
    val nameError: String? = null,

    val editingProductId: String? = null,
    val isEditMode: Boolean = false,

    val imageUrl: String? = null,

    val isLoading: Boolean = false,
    val isProductFound: Boolean? = null,

    val isProductSaved: Boolean? = null,
    val error: AppError? = null
) {
    val isFormValid: Boolean
        get() = nameError == null && (helperText.isNotBlank() || name.isNotBlank())
}
