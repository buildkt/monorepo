package com.buildkt.pricetrack.feature.editsupermarket

import com.buildkt.mvi.TriggersSideEffect

sealed interface EditSupermarketIntent {
    @TriggersSideEffect
    data class PaneLaunched(val supermarketId: String?) : EditSupermarketIntent

    @TriggersSideEffect
    data object BackClicked : EditSupermarketIntent

    @TriggersSideEffect
    data class NameChanged(val value: String) : EditSupermarketIntent

    @TriggersSideEffect
    data class LogoUriChanged(val value: String) : EditSupermarketIntent

    @TriggersSideEffect
    data class MapsLinkChanged(val value: String) : EditSupermarketIntent

    data class NameValidationError(val error: String?) : EditSupermarketIntent
    data class MapsLinkValidationError(val error: String?) : EditSupermarketIntent

    @TriggersSideEffect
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
        @TriggersSideEffect
        data object Success : SaveResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveResult
    }
}
