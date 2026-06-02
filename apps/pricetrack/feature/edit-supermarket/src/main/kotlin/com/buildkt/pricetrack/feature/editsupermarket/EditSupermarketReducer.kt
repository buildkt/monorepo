package com.buildkt.pricetrack.feature.editsupermarket

import com.buildkt.mvi.Reducer

val EditSupermarketReducer: Reducer<EditSupermarketUiState, EditSupermarketIntent> = Reducer { state, intent ->
    when (intent) {
        is EditSupermarketIntent.PaneLaunched -> state.copy(
            editingSupermarketId = intent.supermarketId,
            isLoading = intent.supermarketId != null,
            isEditMode = intent.supermarketId != null,
            saveErrorMessage = null,
        )

        is EditSupermarketIntent.LoadSupermarketResult.Success -> state.copy(
            isLoading = false,
            name = intent.name,
            logoUri = intent.logoUri,
            mapsLink = intent.mapsLink,
        )

        is EditSupermarketIntent.LoadSupermarketResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        is EditSupermarketIntent.NameChanged -> state.copy(name = intent.value, nameError = null)
        is EditSupermarketIntent.LogoUriChanged -> state.copy(logoUri = intent.value)
        is EditSupermarketIntent.MapsLinkChanged -> state.copy(mapsLink = intent.value, mapsLinkError = null)
        is EditSupermarketIntent.NameValidationError -> state.copy(nameError = intent.error)
        is EditSupermarketIntent.MapsLinkValidationError -> state.copy(mapsLinkError = intent.error)

        is EditSupermarketIntent.SaveClicked -> state.copy(isLoading = true, saveErrorMessage = null)
        is EditSupermarketIntent.SaveResult.Success -> state.copy(isLoading = false)
        is EditSupermarketIntent.SaveResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message,
        )

        else -> state
    }
}
