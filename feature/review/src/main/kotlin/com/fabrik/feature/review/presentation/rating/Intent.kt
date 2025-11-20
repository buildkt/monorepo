package com.fabrik.feature.review.presentation.rating

sealed interface ReviewRatingIntent {

    data class RatingSelected(val rating: Int) : ReviewRatingIntent

    data class DescriptionChanged(val description: String) : ReviewRatingIntent

    object VerifyReview : ReviewRatingIntent
}