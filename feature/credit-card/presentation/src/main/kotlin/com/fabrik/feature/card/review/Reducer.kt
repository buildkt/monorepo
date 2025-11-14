package com.fabrik.feature.card.review

import com.fabrik.mvi.Reducer

class CardReviewReducer(private val sideEffects: CardReviewSideEffects): Reducer<CardReviewUiState, CardReviewIntent>() {

    override fun CardReviewUiState.reduce(intent: CardReviewIntent) = when (intent) {
        CardReviewIntent.Exit -> this
        CardReviewIntent.ExitWithoutSaving -> this
    }

    override fun sideEffect(state: CardReviewUiState, intent: CardReviewIntent) = when (intent) {
        CardReviewIntent.Exit ->  sideEffects.exitPaneSideEffect
        CardReviewIntent.ExitWithoutSaving -> sideEffects.exitPaneWithoutSavingSideEffect
    }
}
