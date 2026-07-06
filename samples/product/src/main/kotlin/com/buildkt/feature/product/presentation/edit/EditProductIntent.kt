package com.buildkt.feature.product.presentation.edit

import com.buildkt.feature.product.domain.Product
sealed interface EditProductIntent {
    data class PaneLaunched(val productId: Long,) : EditProductIntent

    sealed interface LoadResult : EditProductIntent {
        data class Success(val product: Product,) : LoadResult

        data class Failure(val message: String,) : LoadResult
    }
    data class NameChanged(val value: String,) : EditProductIntent
    data class DescriptionChanged(val value: String,) : EditProductIntent
    data class PriceChanged(val value: String,) : EditProductIntent

    data class NameValidationError(val error: String?,) : EditProductIntent

    data class DescriptionValidationError(val error: String?,) : EditProductIntent

    data class PriceValidationError(val error: String?,) : EditProductIntent
    data object SaveClicked : EditProductIntent

    sealed interface SaveResult : EditProductIntent {
        data object Success : SaveResult

        data class Failure(val message: String,) : SaveResult
    }
    data object BackClicked : EditProductIntent
}
