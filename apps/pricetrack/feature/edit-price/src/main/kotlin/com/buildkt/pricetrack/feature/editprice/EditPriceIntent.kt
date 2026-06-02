package com.buildkt.pricetrack.feature.editprice

import com.buildkt.mvi.TriggersSideEffect

sealed interface EditPriceIntent {
    @TriggersSideEffect
    data class PaneLaunched(val productId: String, val priceId: String?) : EditPriceIntent

    @TriggersSideEffect
    data object BackClicked : EditPriceIntent

    @TriggersSideEffect
    data class SupermarketSelected(val supermarketId: String) : EditPriceIntent

    @TriggersSideEffect
    data class AmountChanged(val value: String) : EditPriceIntent

    data class AmountValidationError(val error: String?) : EditPriceIntent
    data class SupermarketValidationError(val error: String?) : EditPriceIntent

    @TriggersSideEffect
    data object SaveClicked : EditPriceIntent

    sealed interface LoadPriceFormResult : EditPriceIntent {
        data class Success(
            val supermarkets: List<SupermarketOption>,
            val selectedSupermarketId: String?,
            val amountInput: String,
            val recordedAtLabel: String?,
            val isEditMode: Boolean,
        ) : LoadPriceFormResult

        data class Failure(val message: String) : LoadPriceFormResult
    }

    sealed interface SaveResult : EditPriceIntent {
        @TriggersSideEffect
        data object Success : SaveResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveResult
    }
}
