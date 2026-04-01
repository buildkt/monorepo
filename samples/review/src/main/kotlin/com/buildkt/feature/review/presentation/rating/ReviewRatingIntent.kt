package com.buildkt.feature.review.presentation.rating

import com.buildkt.mvi.TriggersSideEffect

sealed interface ReviewRatingIntent {
    @TriggersSideEffect
    data object BackClicked : ReviewRatingIntent

    @TriggersSideEffect
    data class RatingSelected(val rating: Int) : ReviewRatingIntent

    @TriggersSideEffect
    data class DescriptionChanged(val description: String) : ReviewRatingIntent

    @TriggersSideEffect
    object VerifyReview : ReviewRatingIntent
}
