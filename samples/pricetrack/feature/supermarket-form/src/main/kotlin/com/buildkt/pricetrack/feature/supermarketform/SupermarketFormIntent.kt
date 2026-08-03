package com.buildkt.pricetrack.feature.supermarketform

sealed interface SupermarketFormIntent {
    data class LoadSupermarket(val supermarketId: String?) : SupermarketFormIntent

    data object NavigateBack : SupermarketFormIntent

    data class NameChanged(val value: String) : SupermarketFormIntent

    data class LogoUriChanged(val value: String) : SupermarketFormIntent

    data class MapsLinkChanged(val value: String) : SupermarketFormIntent

    data class NameValidationError(val error: String?) : SupermarketFormIntent

    data class MapsLinkValidationError(val error: String?) : SupermarketFormIntent

    data object SaveChanges : SupermarketFormIntent

    sealed interface LoadSupermarketResult : SupermarketFormIntent {
        data class Success(
            val name: String,
            val logoUri: String,
            val mapsLink: String,
        ) : LoadSupermarketResult

        data class Failure(val error: Throwable) : LoadSupermarketResult
    }

    sealed interface SaveChangesResult : SupermarketFormIntent {
        data object Success : SaveChangesResult
        data class Failure(val error: Throwable) : SaveChangesResult

        data object FieldsValidationError : SaveChangesResult
    }
}
