package com.buildkt.electronics.feature.createpublication

import androidx.compose.runtime.Immutable
import com.buildkt.electronics.domain.ProductCategory

@Immutable
data class CreatePublicationUiState(
    val isLoading: Boolean = false,
    val name: String = "",
    val nameError: String? = null,
    val description: String = "",
    val descriptionError: String? = null,
    val price: String = "",
    val priceError: String? = null,
    val selectedCategory: ProductCategory? = null,
    val categoryError: String? = null,
    val imageUrl: String = "",
    val isPublished: Boolean = false,
    val error: String? = null,
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() &&
            nameError == null &&
            description.isNotBlank() &&
            descriptionError == null &&
            price.isNotBlank() &&
            priceError == null &&
            selectedCategory != null &&
            categoryError == null
}
