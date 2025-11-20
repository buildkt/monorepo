package com.fabrik.feature.review.presentation.item

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class ReviewItemConfiguration(
    val route: String,
    val sideEffects: ReviewItemSideEffects,
)

data class ReviewItemSideEffects(
    val navigateToStartReview: SideEffect<ReviewItemUiState, ReviewItemIntent> = NoOpSideEffect(),
)