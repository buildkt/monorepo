package com.buildkt.pricetrack.feature.editproduct

import com.buildkt.mvi.TriggersSideEffect

sealed interface EditProductIntent {
    @TriggersSideEffect
    data class PaneLaunched(val productId: String?) : EditProductIntent

    @TriggersSideEffect
    data object BackClicked : EditProductIntent

    @TriggersSideEffect
    data class NameLocalChanged(val value: String) : EditProductIntent

    @TriggersSideEffect
    data class NameDutchChanged(val value: String) : EditProductIntent

    data class NameValidationError(val error: String?) : EditProductIntent

    @TriggersSideEffect
    data object SaveClicked : EditProductIntent

    sealed interface LoadProductResult : EditProductIntent {
        data class Success(
            val nameLocal: String,
            val nameDutch: String,
        ) : LoadProductResult

        data class Failure(val message: String) : LoadProductResult
    }

    sealed interface SaveResult : EditProductIntent {
        @TriggersSideEffect
        data object Success : SaveResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveResult
    }
}
