package com.buildkt.feature.product.presentation.edit

import com.buildkt.feature.product.domain.Product
import com.buildkt.mvi.TriggersSideEffect

sealed interface EditProductIntent {
    @TriggersSideEffect
    data class PaneLaunched(
        val productId: Long,
    ) : EditProductIntent

    sealed interface LoadResult : EditProductIntent {
        data class Success(
            val product: Product,
        ) : LoadResult

        data class Failure(
            val message: String,
        ) : LoadResult
    }

    @TriggersSideEffect
    data class NameChanged(
        val value: String,
    ) : EditProductIntent

    @TriggersSideEffect
    data class DescriptionChanged(
        val value: String,
    ) : EditProductIntent

    @TriggersSideEffect
    data class PriceChanged(
        val value: String,
    ) : EditProductIntent

    data class NameValidationError(
        val error: String?,
    ) : EditProductIntent

    data class DescriptionValidationError(
        val error: String?,
    ) : EditProductIntent

    data class PriceValidationError(
        val error: String?,
    ) : EditProductIntent

    @TriggersSideEffect
    data object SaveClicked : EditProductIntent

    sealed interface SaveResult : EditProductIntent {
        @TriggersSideEffect
        data object Success : SaveResult

        data class Failure(
            val message: String,
        ) : SaveResult
    }

    @TriggersSideEffect
    data object BackClicked : EditProductIntent
}
