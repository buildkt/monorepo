package com.buildkt.pricetrack.feature.productform

import com.buildkt.pricetrack.domain.AppError

sealed interface ProductFormIntent {

    data class HelperTextChanged(val value: String) : ProductFormIntent

    data class HelperTextChangeValidationError(val error: String?) : ProductFormIntent

    data class ImageChanged(val value: String?) : ProductFormIntent

    data object ImageProcessingStarted : ProductFormIntent

    data class ImageSelected(val bytes: ByteArray, val contentType: String) : ProductFormIntent

    data class LoadProduct(val productId: String?) : ProductFormIntent

    sealed interface LoadProductResult : ProductFormIntent {

        data class Success(val name: String, val helperText: String, val imageUrl: String?) : LoadProductResult

        data class Failure(val error: AppError) : LoadProductResult

        data object ProductNotFoundError : LoadProductResult
    }

    data class NameChanged(val value: String) : ProductFormIntent

    data class NameChangeValidationError(val error: String?) : ProductFormIntent

    data object NavigateBack : ProductFormIntent

    data object SaveChanges : ProductFormIntent

    sealed interface SaveChangesResult : ProductFormIntent {

        data object Success : SaveChangesResult

        data class Failure(val error: AppError) : SaveChangesResult

        data object FieldsValidationError : SaveChangesResult
    }
}
