package com.buildkt.feature.review.presentation.summary

import com.buildkt.mvi.WithSideEffect

sealed interface ReviewSummaryIntent {
    @WithSideEffect
    object ChangeReview : ReviewSummaryIntent
    @WithSideEffect
    object SubmitReview : ReviewSummaryIntent
    @WithSideEffect
    object ReviewSubmitted : ReviewSummaryIntent
}