package com.buildkt.pricetrack.feature.priceform

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

@Immutable
data class SupermarketOption(val id: String, val name: String, val logoUri: String? = null)

@Immutable
data class PriceFormUiState(
    val supermarkets: List<SupermarketOption> = emptyList(),
    val selectedSupermarket: SupermarketOption? = null,
    val amountInput: String = "",
    val productId: String = "",
    val editingPriceId: String? = null,
    val recordedAtLabel: String? = null,
    val amountError: AmountValidationErrorType? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isPriceSaved: Boolean? = null,
    val error: AppError? = null,
) {
    val isFormValid: Boolean
        get() = amountError == null && selectedSupermarket != null && amountInput.isNotBlank()
}

fun Supermarket.toOption(): SupermarketOption = SupermarketOption(id = id, name = name, logoUri = logoUri)

enum class AmountValidationErrorType {
    REQUIRED,
    INVALID_FORMAT,
}
