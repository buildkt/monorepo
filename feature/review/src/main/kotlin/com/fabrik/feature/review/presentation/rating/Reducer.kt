package com.fabrik.feature.review.presentation.rating

import com.fabrik.mvi.Reducer

class ReviewRatingReducer : Reducer<ReviewRatingUiState, ReviewRatingIntent>() {

    override fun ReviewRatingUiState.reduce(intent: ReviewRatingIntent) = when (intent) {
        is ReviewRatingIntent.RatingSelected -> copy(rating = intent.rating)
        is ReviewRatingIntent.DescriptionChanged -> copy(description = intent.description)
        ReviewRatingIntent.VerifyReview -> this
    }
}
