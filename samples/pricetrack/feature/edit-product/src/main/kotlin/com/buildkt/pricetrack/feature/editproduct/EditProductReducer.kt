package com.buildkt.pricetrack.feature.editproduct

import com.buildkt.mvi.Reducer

val EditProductReducer: Reducer<EditProductUiState, EditProductIntent> = Reducer { state, intent ->
    when (intent) {
        is EditProductIntent.PaneLaunched -> state.copy(
            editingProductId = intent.productId,
            isLoading = intent.productId != null,
            isEditMode = intent.productId != null,
            saveErrorMessage = null,
        )

        is EditProductIntent.LoadProductResult.Success -> state.copy(
            isLoading = false,
            nameLocal = intent.nameLocal,
            nameDutch = intent.nameDutch,
        )

        is EditProductIntent.LoadProductResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        is EditProductIntent.NameLocalChanged -> state.copy(nameLocal = intent.value, nameError = null)
        is EditProductIntent.NameDutchChanged -> state.copy(nameDutch = intent.value, nameError = null)
        is EditProductIntent.NameValidationError -> state.copy(nameError = intent.error)

        is EditProductIntent.SaveClicked -> state.copy(isLoading = true, saveErrorMessage = null)

        is EditProductIntent.SaveResult.Success -> state.copy(isLoading = false)
        is EditProductIntent.SaveResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        else -> state
    }
}
