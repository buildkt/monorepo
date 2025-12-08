package com.buildkt.feature.product.presentation.edit

import com.buildkt.mvi.Reducer

val editProductReducer = Reducer<EditProductUiState, EditProductIntent> { state, intent ->
    when (intent) {
        is EditProductIntent.PaneLaunched -> state.copy(isLoading = true)
        is EditProductIntent.LoadResult.Success ->
            state.copy(
                isLoading = false,
                originalProduct = intent.product,
                name = intent.product.name,
                description = intent.product.description,
                price = intent.product.price.toString(),
            )

        is EditProductIntent.LoadResult.Failure -> state.copy(isLoading = false)
        is EditProductIntent.NameChanged -> state.copy(name = intent.value)
        is EditProductIntent.DescriptionChanged -> state.copy(description = intent.value)
        is EditProductIntent.PriceChanged -> state.copy(price = intent.value)
        is EditProductIntent.NameValidationError -> state.copy(nameError = intent.error)
        is EditProductIntent.DescriptionValidationError -> state.copy(descriptionError = intent.error)
        is EditProductIntent.PriceValidationError -> state.copy(priceError = intent.error)
        is EditProductIntent.SaveClicked -> state.copy(isSaving = true)
        is EditProductIntent.SaveResult.Success -> state.copy(isSaving = false)
        is EditProductIntent.SaveResult.Failure -> state.copy(isSaving = false)
        is EditProductIntent.BackClicked -> state
    }
}
