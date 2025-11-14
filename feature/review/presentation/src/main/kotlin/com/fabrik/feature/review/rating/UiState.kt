package com.fabrik.feature.review.rating

data class ReviewRatingUiState(
    val rating: Int = 0,
    val description: String = "",
    val maxRating: Int = 5,
    val synchronizing: Boolean = false,
)
