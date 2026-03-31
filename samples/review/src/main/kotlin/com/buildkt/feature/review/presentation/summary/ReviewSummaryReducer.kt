package com.buildkt.feature.review.presentation.summary

import com.buildkt.mvi.Reducer

val ReviewSummaryReducer = Reducer<ReviewSummaryUiState, ReviewSummaryIntent> { state, intent ->

    when (intent) {
        ReviewSummaryIntent.ChangeReview -> state
        ReviewSummaryIntent.ReviewSubmitted -> state.copy(review = state.review.copy(synchronizing = true))
        ReviewSummaryIntent.SubmitReview -> state.copy(review = state.review.copy(synchronizing = false))
        ReviewSummaryIntent.BackClicked -> state
    }
}
