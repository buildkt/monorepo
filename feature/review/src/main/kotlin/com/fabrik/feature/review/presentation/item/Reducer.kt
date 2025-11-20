package com.fabrik.feature.review.presentation.item

import com.fabrik.mvi.Reducer

class ReviewItemReducer(private val sideEffects: ReviewItemSideEffects) : Reducer<ReviewItemUiState, ReviewItemIntent>() {

    override fun ReviewItemUiState.reduce(intent: ReviewItemIntent) = when (intent) {
            else -> this
    }

    override fun sideEffect(state: ReviewItemUiState, intent: ReviewItemIntent) = when (intent) {
        ReviewItemIntent.StartReview -> sideEffects.navigateToStartReview
    }
}
