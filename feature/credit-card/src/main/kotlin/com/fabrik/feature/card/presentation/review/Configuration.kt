package com.fabrik.feature.card.review

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect

import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardReviewConfiguration(
    val route: String,
    val sideEffects: CardReviewSideEffects
)

data class CardReviewSideEffects(
    val exitPaneSideEffect: SideEffect<CardReviewUiState, CardReviewIntent> = NoOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<CardReviewUiState, CardReviewIntent> = NoOpSideEffect(),
)
