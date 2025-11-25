package com.fabrik.feature.review.presentation.item

import com.fabrik.mvi.Reducer

class ReviewItemReducer : Reducer<ReviewItemUiState, ReviewItemIntent>() {

    override fun ReviewItemUiState.reduce(intent: ReviewItemIntent) = when (intent) {
            else -> this
    }
}
