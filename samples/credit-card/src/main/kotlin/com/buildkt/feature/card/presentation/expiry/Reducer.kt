package com.buildkt.feature.card.expiry

import com.buildkt.mvi.Reducer

class CardExpiryReducer: Reducer<ExpiryUiState, ExpiryIntent>() {

    override fun ExpiryUiState.reduce(intent: ExpiryIntent) = when (intent) {
        is ExpiryIntent.ExpiryChanged -> copy(input = input.copy(value = intent.expiry, error = null))
        is ExpiryIntent.ExpiryValidated -> copy(input = input.copy(error = intent.error))
        ExpiryIntent.ExpiryCompleted -> this
        ExpiryIntent.ExpiryExitWithoutSave -> this
    }
}
