package com.buildkt.feature.product.presentation.create

import androidx.compose.runtime.Immutable

@Immutable
data class CreateProductUiState(
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val isSaving: Boolean = false,
    val nameError: String? = null,
    val descriptionError: String? = null,
    val priceError: String? = null,
) {
    val canSubmit: Boolean
        get() =
            name.isNotBlank() &&
                description.isNotBlank() &&
                price.isNotBlank() &&
                nameError == null &&
                descriptionError == null &&
                priceError == null &&
                !isSaving
}
