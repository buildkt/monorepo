package com.fabrik.feature.review.presentation.summary

import com.fabrik.mvi.Reducer

class ReviewSummaryReducer : Reducer<ReviewSummaryUiState, ReviewSummaryIntent>() {

    override fun ReviewSummaryUiState.reduce(intent: ReviewSummaryIntent) = when (intent) {
        ReviewSummaryIntent.ChangeReview -> this
        ReviewSummaryIntent.ReviewSubmitted -> copy(review = review.copy(synchronizing = true))
        ReviewSummaryIntent.SubmitReview -> copy(review = review.copy(synchronizing = false))
    }
}
