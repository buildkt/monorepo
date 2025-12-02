package com.buildkt.feature.review.presentation.rating

data class ReviewRatingUiState(
    val rating: Int = 0,
    val description: String = "",
    val maxRating: Int = 5,
    val synchronizing: Boolean = false,
)
