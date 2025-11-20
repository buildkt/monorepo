package com.fabrik.feature.review.presentation.summary

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class ReviewSummaryConfiguration(
    val route: String,
    val sideEffects: ReviewSummarySideEffects,
)

data class ReviewSummarySideEffects(
    val changeReview: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = noOpSideEffect(),
    val submitReview: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = noOpSideEffect(),
    val reviewSubmitted: SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> = noOpSideEffect(),
)