package com.buildkt.feature.card.presentation.number

import com.buildkt.mvi.Reducer

val cardNumberReducer = Reducer<CardNumberUiState, CardNumberIntent> { state, intent ->
    when (intent) {
        is CardNumberIntent.CardNumberChanged -> state.copy(
            input = state.input.copy(value = intent.newNumber, error = null)
        )
        is CardNumberIntent.DetectedCardType -> state
        is CardNumberIntent.CardNumberValidated -> state.copy(input = state.input.copy(error = intent.error))
        is CardNumberIntent.CardNumberExitWithoutSave -> state
        is CardNumberIntent.CardNumberCompleted -> state
    }
}
