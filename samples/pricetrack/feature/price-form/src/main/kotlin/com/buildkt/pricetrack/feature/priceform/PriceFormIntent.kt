package com.buildkt.pricetrack.feature.priceform

sealed interface PriceFormIntent {
    data class LoadPriceForm(val productId: String, val priceId: String?) : PriceFormIntent

    data object NavigateBack : PriceFormIntent
    data class SupermarketSelected(val supermarketId: String) : PriceFormIntent
    data class AmountChanged(val value: String) : PriceFormIntent

    data class AmountValidationError(val error: String?) : PriceFormIntent
    data class SupermarketValidationError(val error: String?) : PriceFormIntent

    data object SaveChanges : PriceFormIntent

    data object DeletePrice : PriceFormIntent

    sealed interface LoadPriceFormResult : PriceFormIntent {
        data class Success(
            val supermarkets: List<SupermarketOption>,
            val selectedSupermarketId: String?,
            val amountInput: String,
            val recordedAtLabel: String?,
            val isEditMode: Boolean,
        ) : LoadPriceFormResult

        data class Failure(val error: Throwable) : LoadPriceFormResult
    }

    sealed interface SaveChangesResult : PriceFormIntent {

        data object Success : SaveChangesResult

        data class Failure(val error: Throwable) : SaveChangesResult

        data object FieldsValidationError : SaveChangesResult
    }

    sealed interface DeletePriceResult : PriceFormIntent {

        data object Success : DeletePriceResult

        data class Failure(val error: Throwable) : DeletePriceResult
    }
}
