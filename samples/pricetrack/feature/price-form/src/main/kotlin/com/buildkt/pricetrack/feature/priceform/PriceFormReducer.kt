package com.buildkt.pricetrack.feature.priceform

import com.buildkt.mvi.Reducer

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
            selectedSupermarketId = intent.selectedSupermarketId,
            amountInput = intent.amountInput,
            recordedAtLabel = intent.recordedAtLabel,
            isEditMode = intent.isEditMode,
            error = null,
        )

        is PriceFormIntent.LoadPriceFormResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is PriceFormIntent.SupermarketSelected -> state.copy(
            selectedSupermarketId = intent.supermarketId,
            supermarketError = null,
        )

        is PriceFormIntent.AmountChanged -> state.copy(amountInput = intent.value, amountError = null)
        is PriceFormIntent.AmountValidationError -> state.copy(amountError = intent.error)
        is PriceFormIntent.SupermarketValidationError -> state.copy(supermarketError = intent.error)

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
