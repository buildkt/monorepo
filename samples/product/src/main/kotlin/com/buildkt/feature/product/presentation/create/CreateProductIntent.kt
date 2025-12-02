package com.buildkt.feature.product.presentation.create

import com.buildkt.mvi.WithSideEffect

sealed interface CreateProductIntent {
    @WithSideEffect
    data class NameChanged(
        val value: String,
    ) : CreateProductIntent

    @WithSideEffect
    data class DescriptionChanged(
        val value: String,
    ) : CreateProductIntent

    @WithSideEffect
    data class PriceChanged(
        val value: String,
    ) : CreateProductIntent

    data class NameValidationError(
        val error: String?,
    ) : CreateProductIntent

    data class DescriptionValidationError(
        val error: String?,
    ) : CreateProductIntent

    data class PriceValidationError(
        val error: String?,
    ) : CreateProductIntent

    @WithSideEffect
    data object SaveClicked : CreateProductIntent

    sealed interface SaveResult : CreateProductIntent {
        @WithSideEffect
        data object Success : SaveResult

        data class Failure(
            val message: String,
        ) : SaveResult
    }

    @WithSideEffect
    data object BackClicked : CreateProductIntent
}
