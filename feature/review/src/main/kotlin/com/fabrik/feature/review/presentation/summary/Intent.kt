package com.fabrik.feature.review.presentation.summary

sealed interface ReviewSummaryIntent {

    object ChangeReview : ReviewSummaryIntent

    object SubmitReview : ReviewSummaryIntent

    object ReviewSubmitted : ReviewSummaryIntent
}