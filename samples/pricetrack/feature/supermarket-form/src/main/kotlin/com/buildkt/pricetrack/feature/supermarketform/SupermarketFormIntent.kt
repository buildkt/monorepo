package com.buildkt.pricetrack.feature.supermarketform

import com.buildkt.pricetrack.domain.AppError

sealed interface SupermarketFormIntent {
    data class LoadSupermarket(val supermarketId: String?) : SupermarketFormIntent

    data object NavigateBack : SupermarketFormIntent

    data class NameChanged(val value: String) : SupermarketFormIntent

    data class LogoUriChanged(val value: String) : SupermarketFormIntent

    data class MapsLinkChanged(val value: String) : SupermarketFormIntent

    data class NameValidationError(val error: NameValidationErrorType?) : SupermarketFormIntent

    data class MapsLinkValidationError(val error: MapsLinkValidationErrorType?) : SupermarketFormIntent

    data object SaveChanges : SupermarketFormIntent

    sealed interface LoadSupermarketResult : SupermarketFormIntent {
        data class Success(val name: String, val logoUri: String, val mapsLink: String,) : LoadSupermarketResult

        data class Failure(val error: AppError) : LoadSupermarketResult
    }

    sealed interface SaveChangesResult : SupermarketFormIntent {
        data object Success : SaveChangesResult
        data class Failure(val error: AppError) : SaveChangesResult

        data object FieldsValidationError : SaveChangesResult
    }
}
