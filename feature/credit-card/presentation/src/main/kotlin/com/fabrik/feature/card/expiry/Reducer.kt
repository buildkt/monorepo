package com.fabrik.feature.card.expiry

import com.fabrik.mvi.Reducer

class CardExpiryReducer(
    private val sideEffects: ExpirySideEffects,
): Reducer<ExpiryUiState, ExpiryIntent>() {

    override fun ExpiryUiState.reduce(intent: ExpiryIntent) = when (intent) {
        is ExpiryIntent.ExpiryChanged -> copy(input = input.copy(value = intent.expiry, error = null))
        is ExpiryIntent.ExpiryValidated -> copy(input = input.copy(error = intent.error))
        ExpiryIntent.ExpiryCompleted -> this
        ExpiryIntent.ExpiryExitWithoutSave -> this
    }

    override fun sideEffect(state: ExpiryUiState, intent: ExpiryIntent) = when (intent) {
        is ExpiryIntent.ExpiryChanged -> sideEffects.validateExpirySideEffect
        is ExpiryIntent.ExpiryValidated -> null
        is ExpiryIntent.ExpiryCompleted ->  sideEffects.exitPaneSideEffect
        ExpiryIntent.ExpiryExitWithoutSave -> sideEffects.exitPaneWithoutSavingSideEffect
    }
}
