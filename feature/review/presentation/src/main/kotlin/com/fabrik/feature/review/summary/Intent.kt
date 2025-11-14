package com.fabrik.feature.review.summary

sealed interface ReviewSummaryIntent {

    object ChangeReview : ReviewSummaryIntent

    object SubmitReview : ReviewSummaryIntent

    object ReviewSubmitted : ReviewSummaryIntent
}