package com.buildkt.feature.review.presentation.rating

import com.buildkt.mvi.Reducer

val reviewRatingReducer = Reducer<ReviewRatingUiState, ReviewRatingIntent> { state, intent ->
    when (intent) {
        is ReviewRatingIntent.RatingSelected -> state.copy(rating = intent.rating)
        is ReviewRatingIntent.DescriptionChanged -> state.copy(description = intent.description)
        ReviewRatingIntent.VerifyReview -> state
        ReviewRatingIntent.BackClicked -> state
    }
}
