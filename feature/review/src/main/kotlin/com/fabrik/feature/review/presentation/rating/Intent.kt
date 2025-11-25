package com.fabrik.feature.review.presentation.rating

import com.fabrik.mvi.WithSideEffect

sealed interface ReviewRatingIntent {
    @WithSideEffect
    data class RatingSelected(val rating: Int) : ReviewRatingIntent
    @WithSideEffect
    data class DescriptionChanged(val description: String) : ReviewRatingIntent
    @WithSideEffect
    object VerifyReview : ReviewRatingIntent
}