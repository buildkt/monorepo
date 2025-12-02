package com.buildkt.feature.card.number

import com.buildkt.mvi.Reducer

class CardNumberReducer: Reducer<CardNumberUiState, CardNumberIntent>() {

    override fun CardNumberUiState.reduce(intent: CardNumberIntent) = when (intent) {
        is CardNumberIntent.CardNumberChanged -> copy(input = input.copy(value = intent.newNumber, error = null))
        is CardNumberIntent.DetectedCardType -> this
        is CardNumberIntent.CardNumberValidated -> copy(input = input.copy(error = intent.error))
        is CardNumberIntent.CardNumberExitWithoutSave -> this
        is CardNumberIntent.CardNumberCompleted -> this
    }
}
