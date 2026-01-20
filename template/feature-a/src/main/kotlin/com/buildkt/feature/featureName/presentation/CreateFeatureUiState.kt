package com.buildkt.feature.featureName.presentation

import androidx.compose.runtime.Immutable

@Immutable
data class CreateFeatureUiState(
    val field1: String = "",
    val field1Error: String? = null,
    val isLoading: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val isFormValid: Boolean get() = field1.isNotBlank() && field1Error == null
}
