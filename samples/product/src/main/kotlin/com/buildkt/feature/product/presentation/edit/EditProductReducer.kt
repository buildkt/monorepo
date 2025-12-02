package com.buildkt.feature.product.presentation.edit

import com.buildkt.mvi.Reducer

class EditProductReducer : Reducer<EditProductUiState, EditProductIntent>() {
    override fun EditProductUiState.reduce(intent: EditProductIntent): EditProductUiState =
        when (intent) {
            is EditProductIntent.PaneLaunched -> copy(isLoading = true)
            is EditProductIntent.LoadResult.Success ->
                copy(
                    isLoading = false,
                    originalProduct = intent.product,
                    name = intent.product.name,
                    description = intent.product.description,
                    price = intent.product.price.toString(),
                )

            is EditProductIntent.LoadResult.Failure -> copy(isLoading = false)
            is EditProductIntent.NameChanged -> copy(name = intent.value)
            is EditProductIntent.DescriptionChanged -> copy(description = intent.value)
            is EditProductIntent.PriceChanged -> copy(price = intent.value)
            is EditProductIntent.NameValidationError -> copy(nameError = intent.error)
            is EditProductIntent.DescriptionValidationError -> copy(descriptionError = intent.error)
            is EditProductIntent.PriceValidationError -> copy(priceError = intent.error)
            is EditProductIntent.SaveClicked -> copy(isSaving = true)
            is EditProductIntent.SaveResult.Success -> copy(isSaving = false)
            is EditProductIntent.SaveResult.Failure -> copy(isSaving = false)
            is EditProductIntent.BackClicked -> this
        }
}
