package com.buildkt.feature.product.presentation.edit

import com.buildkt.feature.product.domain.Product
import com.buildkt.mvi.WithSideEffect

sealed interface EditProductIntent {
    @WithSideEffect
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

    @WithSideEffect
    data class NameChanged(
        val value: String,
    ) : EditProductIntent

    @WithSideEffect
    data class DescriptionChanged(
        val value: String,
    ) : EditProductIntent

    @WithSideEffect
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

    @WithSideEffect
    data object SaveClicked : EditProductIntent

    sealed interface SaveResult : EditProductIntent {
        @WithSideEffect
        data object Success : SaveResult

        data class Failure(
            val message: String,
        ) : SaveResult
    }

    @WithSideEffect
    data object BackClicked : EditProductIntent
}
