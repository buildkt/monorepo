package com.buildkt.feature.review.presentation.summary

import com.buildkt.mvi.TriggersSideEffect

sealed interface ReviewSummaryIntent {
    @TriggersSideEffect
    object ChangeReview : ReviewSummaryIntent
    @TriggersSideEffect
    object SubmitReview : ReviewSummaryIntent
    @TriggersSideEffect
    object ReviewSubmitted : ReviewSummaryIntent
}