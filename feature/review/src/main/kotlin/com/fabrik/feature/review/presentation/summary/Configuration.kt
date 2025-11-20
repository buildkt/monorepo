package com.fabrik.feature.review.presentation.summary

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class ReviewSummaryConfiguration(
    val route: String,
    val sideEffects: ReviewSummarySideEffects,
)

data class ReviewSummarySideEffects(
    val changeReview: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = NoOpSideEffect(),
    val submitReview: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = NoOpSideEffect(),
    val reviewSubmitted: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = NoOpSideEffect(),
)