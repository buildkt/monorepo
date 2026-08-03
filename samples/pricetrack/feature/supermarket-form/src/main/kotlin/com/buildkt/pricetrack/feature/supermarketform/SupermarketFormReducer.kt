package com.buildkt.pricetrack.feature.supermarketform

import com.buildkt.mvi.Reducer

val SupermarketFormReducer: Reducer<SupermarketFormUiState, SupermarketFormIntent> = Reducer { state, intent ->
    when (intent) {
        is SupermarketFormIntent.LoadSupermarket -> state.copy(
            editingSupermarketId = intent.supermarketId,
            isLoading = intent.supermarketId != null,
            isEditMode = intent.supermarketId != null,
            saveSupermarketError = null,
            isSupermarketSaved = null,
        )

        is SupermarketFormIntent.LoadSupermarketResult.Success -> state.copy(
            isLoading = false,
            name = intent.name,
            logoUri = intent.logoUri,
            mapsLink = intent.mapsLink,
        )

        is SupermarketFormIntent.LoadSupermarketResult.Failure -> state.copy(
            isLoading = false,
            saveSupermarketError = intent.error,
        )

        is SupermarketFormIntent.NameChanged -> state.copy(name = intent.value, nameError = null)
        is SupermarketFormIntent.LogoUriChanged -> state.copy(logoUri = intent.value)
        is SupermarketFormIntent.MapsLinkChanged -> state.copy(mapsLink = intent.value, mapsLinkError = null)
        is SupermarketFormIntent.NameValidationError -> state.copy(nameError = intent.error)
        is SupermarketFormIntent.MapsLinkValidationError -> state.copy(mapsLinkError = intent.error)

        is SupermarketFormIntent.SaveChanges -> state.copy(
            isLoading = true,
            saveSupermarketError = null,
            isSupermarketSaved = null,
        )
        is SupermarketFormIntent.SaveChangesResult.Success -> state.copy(
            isLoading = false,
            isSupermarketSaved = true,
        )
        is SupermarketFormIntent.SaveChangesResult.Failure -> state.copy(
            isLoading = false,
            isSupermarketSaved = false,
            saveSupermarketError = intent.error,
        )
        is SupermarketFormIntent.SaveChangesResult.FieldsValidationError -> state.copy(
            isLoading = false,
            isSupermarketSaved = false,
        )

        else -> state
    }
}
