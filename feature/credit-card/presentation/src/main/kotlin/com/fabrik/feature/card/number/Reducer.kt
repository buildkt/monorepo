package com.fabrik.feature.card.number

import com.fabrik.mvi.Reducer

class CardNumberReducer(
    private val sideEffects: CardNumberSideEffects,
): Reducer<CardNumberUiState, CardNumberIntent>() {

    override fun CardNumberUiState.reduce(intent: CardNumberIntent) = when (intent) {
        is CardNumberIntent.CardNumberChanged -> copy(input = input.copy(value = intent.newNumber, error = null))
        is CardNumberIntent.DetectedCardType -> this
        is CardNumberIntent.CardNumberValidated -> copy(input = input.copy(error = intent.error))
        is CardNumberIntent.CardNumberExitWithoutSave -> this
        is CardNumberIntent.CardNumberCompleted -> this
    }

    override fun sideEffect(state: CardNumberUiState, intent: CardNumberIntent) = when (intent) {
        is CardNumberIntent.CardNumberChanged -> sideEffects.validateNumberSideEffect
        is CardNumberIntent.DetectedCardType -> sideEffects.detectCardTypeSideEffect
        is CardNumberIntent.CardNumberValidated ->  null
        is CardNumberIntent.CardNumberExitWithoutSave -> sideEffects.exitPaneWithoutSavingSideEffect
        is CardNumberIntent.CardNumberCompleted -> sideEffects.exitPaneSideEffect
    }
}
