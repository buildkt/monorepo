package com.buildkt.feature.product.presentation.create

import com.buildkt.mvi.Reducer

val createProductReducer = Reducer<CreateProductUiState, CreateProductIntent> { state, intent ->
    when (intent) {
        is CreateProductIntent.NameChanged -> state.copy(name = intent.value)
        is CreateProductIntent.DescriptionChanged -> state.copy(description = intent.value)
        is CreateProductIntent.PriceChanged -> state.copy(price = intent.value)
        is CreateProductIntent.NameValidationError -> state.copy(nameError = intent.error)
        is CreateProductIntent.DescriptionValidationError -> state.copy(descriptionError = intent.error)
        is CreateProductIntent.PriceValidationError -> state.copy(priceError = intent.error)
        is CreateProductIntent.SaveClicked -> state.copy(isSaving = true)
        is CreateProductIntent.SaveResult.Success -> state.copy(isSaving = false)
        is CreateProductIntent.SaveResult.Failure -> state.copy(isSaving = false)
        is CreateProductIntent.BackClicked -> state
    }
}
