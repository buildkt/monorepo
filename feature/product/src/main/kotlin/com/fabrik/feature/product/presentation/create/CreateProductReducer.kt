package com.fabrik.feature.product.presentation.create

import com.fabrik.mvi.Reducer

class CreateProductReducer : Reducer<CreateProductUiState, CreateProductIntent>() {
    override fun CreateProductUiState.reduce(intent: CreateProductIntent): CreateProductUiState {
        return when (intent) {
            is CreateProductIntent.NameChanged -> copy(name = intent.value)
            is CreateProductIntent.DescriptionChanged -> copy(description = intent.value)
            is CreateProductIntent.PriceChanged -> copy(price = intent.value)
            is CreateProductIntent.NameValidationError -> copy(nameError = intent.error)
            is CreateProductIntent.DescriptionValidationError -> copy(descriptionError = intent.error)
            is CreateProductIntent.PriceValidationError -> copy(priceError = intent.error)
            is CreateProductIntent.SaveClicked -> copy(isSaving = true)
            is CreateProductIntent.SaveResult.Success -> copy(isSaving = false)
            is CreateProductIntent.SaveResult.Failure -> copy(isSaving = false)
            is CreateProductIntent.BackClicked -> this
        }
    }
}