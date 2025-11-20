package com.fabrik.feature.card.cvv

import com.fabrik.mvi.Reducer

class CardCvvReducer(
    private val sideEffects: CardCvvSideEffects,
): Reducer<CvvUiState, CvvIntent>() {

    override fun CvvUiState.reduce(intent: CvvIntent) = when (intent) {
        is CvvIntent.CvvChanged -> copy(input = input.copy(value = intent.cvv, error = null))
        is CvvIntent.CvvValidated -> copy(input = input.copy(error = intent.error))
        CvvIntent.CvvCompleted -> this
        CvvIntent.CvvExitWithoutSave -> this
    }

    override fun sideEffect(state: CvvUiState, intent: CvvIntent) = when (intent) {
        is CvvIntent.CvvChanged -> sideEffects.validateCvvSideEffect
        is CvvIntent.CvvValidated -> null
        is CvvIntent.CvvCompleted ->  sideEffects.exitPaneSideEffect
        CvvIntent.CvvExitWithoutSave -> sideEffects.exitPaneWithoutSavingSideEffect
    }
}
