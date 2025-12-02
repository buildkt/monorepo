package com.buildkt.feature.card.review

import com.buildkt.mvi.Reducer

class CardReviewReducer: Reducer<CardReviewUiState, CardReviewIntent>() {

    override fun CardReviewUiState.reduce(intent: CardReviewIntent) = when (intent) {
        CardReviewIntent.Exit -> this
        CardReviewIntent.ExitWithoutSaving -> this
    }
}
