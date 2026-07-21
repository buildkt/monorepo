package com.buildkt.pricetrack.feature.editprice

sealed interface EditPriceIntent {
    data class PaneLaunched(val productId: String, val priceId: String?) : EditPriceIntent
    data object BackClicked : EditPriceIntent
    data class SupermarketSelected(val supermarketId: String) : EditPriceIntent
    data class AmountChanged(val value: String) : EditPriceIntent

    data class AmountValidationError(val error: String?) : EditPriceIntent
    data class SupermarketValidationError(val error: String?) : EditPriceIntent
    data object SaveClicked : EditPriceIntent
    data object DeleteClicked : EditPriceIntent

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
        data object Success : SaveResult
        data class Failure(val message: String) : SaveResult
    }

    sealed interface DeleteResult : EditPriceIntent {
        data object Success : DeleteResult
        data class Failure(val message: String) : DeleteResult
    }
}
