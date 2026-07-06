package com.buildkt.feature.review.presentation.summary

sealed interface ReviewSummaryIntent {
    data object BackClicked : ReviewSummaryIntent
    object ChangeReview : ReviewSummaryIntent
    object SubmitReview : ReviewSummaryIntent
    object ReviewSubmitted : ReviewSummaryIntent
}
