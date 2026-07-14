package com.buildkt.pricetrack.feature.editsupermarket

sealed interface EditSupermarketIntent {
    data class PaneLaunched(val supermarketId: String?) : EditSupermarketIntent
    data object BackClicked : EditSupermarketIntent
    data class NameChanged(val value: String) : EditSupermarketIntent
    data class LogoUriChanged(val value: String) : EditSupermarketIntent
    data class MapsLinkChanged(val value: String) : EditSupermarketIntent

    data class NameValidationError(val error: String?) : EditSupermarketIntent
    data class MapsLinkValidationError(val error: String?) : EditSupermarketIntent
    data object SaveClicked : EditSupermarketIntent

    sealed interface LoadSupermarketResult : EditSupermarketIntent {
        data class Success(
            val name: String,
            val logoUri: String,
            val mapsLink: String,
        ) : LoadSupermarketResult

        data class Failure(val message: String) : LoadSupermarketResult
    }

    sealed interface SaveResult : EditSupermarketIntent {
        data object Success : SaveResult
        data class Failure(val message: String) : SaveResult
    }
}
