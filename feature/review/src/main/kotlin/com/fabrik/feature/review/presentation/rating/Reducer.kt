package com.fabrik.feature.review.presentation.rating

import com.fabrik.mvi.Reducer

class ReviewRatingReducer(private val sideEffects: ReviewRatingSideEffects) : Reducer<ReviewRatingUiState, ReviewRatingIntent>() {

    override fun ReviewRatingUiState.reduce(intent: ReviewRatingIntent) = when (intent) {
        is ReviewRatingIntent.RatingSelected -> copy(rating = intent.rating)
        is ReviewRatingIntent.DescriptionChanged -> copy(description = intent.description)
        ReviewRatingIntent.VerifyReview -> this
    }

    override fun sideEffect(state: ReviewRatingUiState, intent: ReviewRatingIntent) = when (intent) {
        is ReviewRatingIntent.DescriptionChanged -> null // TODO validate
        is ReviewRatingIntent.RatingSelected -> null // TODO validate
        ReviewRatingIntent.VerifyReview -> sideEffects.navigateToVerifyReview
    }
}
