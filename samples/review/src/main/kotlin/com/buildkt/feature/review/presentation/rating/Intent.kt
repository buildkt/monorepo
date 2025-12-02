package com.buildkt.feature.review.presentation.rating

import com.buildkt.mvi.WithSideEffect

sealed interface ReviewRatingIntent {
    @WithSideEffect
    data class RatingSelected(val rating: Int) : ReviewRatingIntent
    @WithSideEffect
    data class DescriptionChanged(val description: String) : ReviewRatingIntent
    @WithSideEffect
    object VerifyReview : ReviewRatingIntent
}