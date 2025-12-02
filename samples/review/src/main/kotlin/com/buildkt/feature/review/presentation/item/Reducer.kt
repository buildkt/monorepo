package com.buildkt.feature.review.presentation.item

import com.buildkt.mvi.Reducer

class ReviewItemReducer : Reducer<ReviewItemUiState, ReviewItemIntent>() {

    override fun ReviewItemUiState.reduce(intent: ReviewItemIntent) = when (intent) {
            else -> this
    }
}
