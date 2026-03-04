package com.buildkt.feature.featurea

import androidx.compose.runtime.Immutable

@Immutable
data class CreateFeatureUiState(
    val field1: String = "",
    val field1Error: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
) {
    val isFormValid: Boolean
        get() = field1.isNotBlank() && field1Error == null

    val canSubmit: Boolean
        get() = isFormValid && !isSaving
}
