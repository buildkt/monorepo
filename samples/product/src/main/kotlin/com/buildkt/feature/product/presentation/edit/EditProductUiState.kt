package com.buildkt.feature.product.presentation.edit

import androidx.compose.runtime.Immutable
import com.buildkt.feature.product.domain.Product

@Immutable
data class EditProductUiState(
    val originalProduct: Product? = null,
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val nameError: String? = null,
    val descriptionError: String? = null,
    val priceError: String? = null,
) {
    val hasChanges: Boolean
        get() =
            originalProduct?.name != name ||
                originalProduct?.description != description ||
                originalProduct?.price.toString() != price

    val canSubmit: Boolean
        get() =
            name.isNotBlank() &&
                description.isNotBlank() &&
                price.isNotBlank() &&
                hasChanges &&
                !isSaving &&
                nameError == null &&
                descriptionError == null &&
                priceError == null
}
