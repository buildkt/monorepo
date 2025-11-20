package com.fabrik.feature.review.presentation.summary

import com.fabrik.mvi.Reducer

class ReviewSummaryReducer(private val sideEffects: ReviewSummarySideEffects) : Reducer<ReviewSummaryUiState, ReviewSummaryIntent>() {

    override fun ReviewSummaryUiState.reduce(intent: ReviewSummaryIntent) = when (intent) {
        ReviewSummaryIntent.ChangeReview -> this
        ReviewSummaryIntent.ReviewSubmitted -> copy(review = review.copy(synchronizing = true))
        ReviewSummaryIntent.SubmitReview -> copy(review = review.copy(synchronizing = false))
    }

    override fun sideEffect(state: ReviewSummaryUiState, intent: ReviewSummaryIntent) = when (intent) {
        is ReviewSummaryIntent.ChangeReview -> sideEffects.changeReview
        is ReviewSummaryIntent.SubmitReview -> sideEffects.submitReview
        is ReviewSummaryIntent.ReviewSubmitted -> sideEffects.reviewSubmitted
    }
}
