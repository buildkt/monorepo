package com.buildkt.pricetrack.feature.priceform

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val PriceFormReducer: Reducer<PriceFormUiState, PriceFormIntent> = Reducer { state, intent ->
    when (intent) {
        is PriceFormIntent.LoadPriceForm -> state.copy(
            productId = intent.productId,
            editingPriceId = intent.priceId,
            isLoading = true,
            isEditMode = intent.priceId != null,
            error = null,
            isPriceSaved = null,
        )

        is PriceFormIntent.LoadPriceFormResult.Success -> state.copy(
            isLoading = false,
            supermarkets = intent.supermarkets,
            selectedSupermarket = SupermarketOption(
                id = intent.selectedSupermarket.id,
                name = intent.selectedSupermarket.name,
                logoUri = intent.selectedSupermarket.logoUri
            ),
            amountInput = state.amountInput.ifBlank { intent.amountInput },
            recordedAtLabel = intent.recordedAtLabel,
            isEditMode = intent.isEditMode,
            error = null,
        )

        is PriceFormIntent.LoadPriceFormResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is PriceFormIntent.HandleSavedState -> when (val savedState = intent.savedState) {
            is PriceFormSavedState.SupermarketSelected -> {
                val alreadyInList = state.supermarkets.any { it.id == savedState.supermarketId }
                val updatedSupermarkets = if (alreadyInList) {
                    state.supermarkets
                } else {
                    state.supermarkets + SupermarketOption(
                        id = savedState.supermarketId,
                        name = savedState.supermarketName
                    )
                }
                state.copy(
                    selectedSupermarket = SupermarketOption(
                        id = savedState.supermarketId,
                        name = savedState.supermarketName,
                        logoUri = savedState.supermarketLogoUri
                    ),
                    supermarkets = updatedSupermarkets,
                )
            }
        }

        is PriceFormIntent.AmountChanged -> state.copy(amountInput = intent.value, amountError = null)

        is PriceFormIntent.AmountValidationError -> state.copy(amountError = intent.error)

        is PriceFormIntent.SaveChanges -> state.copy(
            isLoading = true,
            error = null,
            isPriceSaved = null,
        )

        is PriceFormIntent.SaveChangesResult.Success -> state.copy(
            isLoading = false,
            isPriceSaved = true,
        )

        is PriceFormIntent.SaveChangesResult.Failure -> state.copy(
            isLoading = false,
            isPriceSaved = false,
            error = intent.error,
        )

        is PriceFormIntent.SaveChangesResult.FieldsValidationError -> state.copy(
            isLoading = false,
            isPriceSaved = false,
        )

        is PriceFormIntent.DeletePrice -> state.copy(
            isLoading = true,
            error = null,
        )

        is PriceFormIntent.DeletePriceResult.Success -> state.copy(
            isLoading = false,
        )

        is PriceFormIntent.DeletePriceResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        else -> state
    }
}
