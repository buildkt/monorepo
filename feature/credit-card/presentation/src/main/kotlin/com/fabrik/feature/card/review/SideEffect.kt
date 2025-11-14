package com.fabrik.feature.card.review

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<CardReviewUiState, CardReviewIntent> { null }
