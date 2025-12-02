package com.buildkt.feature.card.cvv

import com.buildkt.mvi.Reducer

class CardCvvReducer: Reducer<CvvUiState, CvvIntent>() {

    override fun CvvUiState.reduce(intent: CvvIntent) = when (intent) {
        is CvvIntent.CvvChanged -> copy(input = input.copy(value = intent.cvv, error = null))
        is CvvIntent.CvvValidated -> copy(input = input.copy(error = intent.error))
        CvvIntent.CvvCompleted -> this
        CvvIntent.CvvExitWithoutSave -> this
    }
}
