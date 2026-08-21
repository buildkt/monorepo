package com.buildkt.pricetrack.feature.priceform

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

@Immutable
data class SupermarketOption(val id: String, val name: String,)

@Immutable
data class PriceFormUiState(
    val supermarkets: List<SupermarketOption> = emptyList(),
    val selectedSupermarketId: String? = null,
    val amountInput: String = "",
    val productId: String = "",
    val editingPriceId: String? = null,
    val recordedAtLabel: String? = null,
    val amountError: String? = null,
    val supermarketError: String? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isPriceSaved: Boolean? = null,
    val error: AppError? = null,
) {
    val isFormValid: Boolean
        get() = amountError == null &&
            supermarketError == null &&
            !selectedSupermarketId.isNullOrBlank() &&
            amountInput.isNotBlank()
}

fun Supermarket.toOption(): SupermarketOption = SupermarketOption(id = id, name = name)
