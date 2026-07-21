package com.buildkt.pricetrack.feature.editprice

import com.buildkt.mvi.Reducer

val EditPriceReducer: Reducer<EditPriceUiState, EditPriceIntent> = Reducer { state, intent ->
    when (intent) {
        is EditPriceIntent.PaneLaunched -> state.copy(
            productId = intent.productId,
            editingPriceId = intent.priceId,
            isLoading = true,
            isEditMode = intent.priceId != null,
            saveErrorMessage = null,
        )

        is EditPriceIntent.LoadPriceFormResult.Success -> state.copy(
            isLoading = false,
            supermarkets = intent.supermarkets,
            selectedSupermarketId = intent.selectedSupermarketId,
            amountInput = intent.amountInput,
            recordedAtLabel = intent.recordedAtLabel,
            isEditMode = intent.isEditMode,
        )

        is EditPriceIntent.LoadPriceFormResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        is EditPriceIntent.SupermarketSelected -> state.copy(
            selectedSupermarketId = intent.supermarketId,
            supermarketError = null,
        )

        is EditPriceIntent.AmountChanged -> state.copy(amountInput = intent.value, amountError = null)
        is EditPriceIntent.AmountValidationError -> state.copy(amountError = intent.error)
        is EditPriceIntent.SupermarketValidationError -> state.copy(supermarketError = intent.error)

        is EditPriceIntent.SaveClicked -> state.copy(isLoading = true, saveErrorMessage = null)
        is EditPriceIntent.SaveResult.Success -> state.copy(isLoading = false)
        is EditPriceIntent.SaveResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        is EditPriceIntent.DeleteClicked -> state.copy(isLoading = true, saveErrorMessage = null)
        is EditPriceIntent.DeleteResult.Success -> state.copy(isLoading = false)
        is EditPriceIntent.DeleteResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        else -> state
    }
}
