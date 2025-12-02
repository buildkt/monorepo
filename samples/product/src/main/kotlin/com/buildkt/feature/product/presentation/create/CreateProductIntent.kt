package com.buildkt.feature.product.presentation.create

import com.buildkt.mvi.TriggersSideEffect

sealed interface CreateProductIntent {
    @TriggersSideEffect
    data class NameChanged(
        val value: String,
    ) : CreateProductIntent

    @TriggersSideEffect
    data class DescriptionChanged(
        val value: String,
    ) : CreateProductIntent

    @TriggersSideEffect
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

    @TriggersSideEffect
    data object SaveClicked : CreateProductIntent

    sealed interface SaveResult : CreateProductIntent {
        @TriggersSideEffect
        data object Success : SaveResult

        data class Failure(
            val message: String,
        ) : SaveResult
    }

    @TriggersSideEffect
    data object BackClicked : CreateProductIntent
}
