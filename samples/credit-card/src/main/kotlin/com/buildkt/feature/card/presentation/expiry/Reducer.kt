package com.buildkt.feature.card.presentation.expiry

import com.buildkt.mvi.Reducer

val cardExpiryReducer = Reducer<ExpiryUiState, ExpiryIntent> { state, intent ->
    when (intent) {
        is ExpiryIntent.ExpiryChanged -> state.copy(input = state.input.copy(value = intent.expiry, error = null))
        is ExpiryIntent.ExpiryValidated -> state.copy(input = state.input.copy(error = intent.error))
        ExpiryIntent.ExpiryCompleted -> state
        ExpiryIntent.ExpiryExitWithoutSave -> state
    }
}
