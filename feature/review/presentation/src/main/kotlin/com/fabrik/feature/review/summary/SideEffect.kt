package com.fabrik.feature.review.summary

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<ReviewSummaryUiState, ReviewSummaryIntent> { null }