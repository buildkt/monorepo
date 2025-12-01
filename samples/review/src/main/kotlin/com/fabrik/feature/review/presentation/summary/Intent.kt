package com.fabrik.feature.review.presentation.summary

import com.fabrik.mvi.WithSideEffect

sealed interface ReviewSummaryIntent {
    @WithSideEffect
    object ChangeReview : ReviewSummaryIntent
    @WithSideEffect
    object SubmitReview : ReviewSummaryIntent
    @WithSideEffect
    object ReviewSubmitted : ReviewSummaryIntent
}