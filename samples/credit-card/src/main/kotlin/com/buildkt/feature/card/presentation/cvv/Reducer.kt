package com.buildkt.feature.card.presentation.cvv

import com.buildkt.mvi.Reducer

val cardCvvReducer = Reducer<CvvUiState, CvvIntent> { state, intent ->

    when (intent) {
        is CvvIntent.CvvChanged -> state.copy(input = state.input.copy(value = intent.cvv, error = null))
        is CvvIntent.CvvValidated -> state.copy(input = state.input.copy(error = intent.error))
        CvvIntent.CvvCompleted -> state
        CvvIntent.CvvExitWithoutSave -> state
    }
}
