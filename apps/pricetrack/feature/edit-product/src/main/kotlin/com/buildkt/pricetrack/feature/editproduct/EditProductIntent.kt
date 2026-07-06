package com.buildkt.pricetrack.feature.editproduct

sealed interface EditProductIntent {
    data class PaneLaunched(val productId: String?) : EditProductIntent
    data object BackClicked : EditProductIntent
    data class NameLocalChanged(val value: String) : EditProductIntent
    data class NameDutchChanged(val value: String) : EditProductIntent

    data class NameValidationError(val error: String?) : EditProductIntent
    data object SaveClicked : EditProductIntent

    sealed interface LoadProductResult : EditProductIntent {
        data class Success(
            val nameLocal: String,
            val nameDutch: String,
        ) : LoadProductResult

        data class Failure(val message: String) : LoadProductResult
    }

    sealed interface SaveResult : EditProductIntent {
        data object Success : SaveResult
        data class Failure(val message: String) : SaveResult
    }
}
