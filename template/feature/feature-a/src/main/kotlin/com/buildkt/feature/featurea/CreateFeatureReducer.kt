package com.buildkt.feature.featurea

import com.buildkt.mvi.Reducer

val CreateFeatureReducer: Reducer<CreateFeatureUiState, CreateFeatureIntent> =
    Reducer { state, intent ->
        when (intent) {
            CreateFeatureIntent.BackClicked -> state

            is CreateFeatureIntent.Field1Changed -> state.copy(
                field1 = intent.value,
                field1Error = null,
            )

            is CreateFeatureIntent.Field1ValidationResult -> state.copy(
                field1Error = intent.error,
            )

            CreateFeatureIntent.SaveDomain -> state.copy(
                isSaving = true,
                error = null,
            )

            CreateFeatureIntent.SaveDomainResult.Success -> state.copy(
                isSaving = false,
            )

            is CreateFeatureIntent.SaveDomainResult.Failure -> state.copy(
                isSaving = false,
                error = intent.message,
            )
        }
    }
