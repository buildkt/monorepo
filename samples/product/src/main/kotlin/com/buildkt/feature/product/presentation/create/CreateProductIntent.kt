package com.buildkt.feature.product.presentation.create

sealed interface CreateProductIntent {
    data class NameChanged(val value: String,) : CreateProductIntent
    data class DescriptionChanged(val value: String,) : CreateProductIntent
    data class PriceChanged(val value: String,) : CreateProductIntent

    data class NameValidationError(val error: String?,) : CreateProductIntent

    data class DescriptionValidationError(val error: String?,) : CreateProductIntent

    data class PriceValidationError(val error: String?,) : CreateProductIntent
    data object SaveClicked : CreateProductIntent

    sealed interface SaveResult : CreateProductIntent {
        data object Success : SaveResult

        data class Failure(val message: String,) : SaveResult
    }
    data object BackClicked : CreateProductIntent
}
