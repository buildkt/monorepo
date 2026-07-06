package com.buildkt.feature.review.presentation.rating

sealed interface ReviewRatingIntent {
    data object BackClicked : ReviewRatingIntent
    data class RatingSelected(val rating: Int) : ReviewRatingIntent
    data class DescriptionChanged(val description: String) : ReviewRatingIntent
    object VerifyReview : ReviewRatingIntent
}
