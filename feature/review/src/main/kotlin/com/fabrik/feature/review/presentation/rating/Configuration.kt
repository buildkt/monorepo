package com.fabrik.feature.review.presentation.rating

import com.fabrik.mvi.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class ReviewRatingConfiguration(
    val route: String,
    val sideEffects: ReviewRatingSideEffects,
)

data class ReviewRatingSideEffects(
    val navigateToVerifyReview: SideEffect<ReviewRatingUiState, ReviewRatingIntent> = noOpSideEffect(),
)