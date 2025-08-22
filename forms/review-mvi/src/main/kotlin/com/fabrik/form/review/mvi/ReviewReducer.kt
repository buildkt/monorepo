package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.form.review.ReviewSideEffect
import com.fabrik.form.review.ReviewUiState
import com.fabrik.form.review.ReviewValidator
import com.fabrik.mvi.Reducer

class ReviewReducer(private val reviewValidator: ReviewValidator) : Reducer<ReviewUiState<String>, ReviewEvent, ReviewSideEffect> {

    override fun reduce(state: ReviewUiState<String>, intent: ReviewEvent, throwSideEffect: (ReviewSideEffect) -> Unit): ReviewUiState<String> = when (intent) {
        is ReviewEvent.RatingSelected -> {
            val newReview = state
                .review
                ?.copy(rating = intent.rating)
                ?: ReviewRatingUiState(rating = intent.rating)

            state.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            )
        }

        is ReviewEvent.DescriptionChanged -> {
            val newReview = state
                .review
                ?.copy(description = intent.description)
                ?: ReviewRatingUiState(description = intent.description)

            state.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            )
        }

        ReviewEvent.SubmitReview -> {
            val newReview = state
                .review
                ?.copy(synchronizing = true)
                ?: ReviewRatingUiState(synchronizing = true)

            state.copy(review = newReview)
        }

        ReviewEvent.ReviewSubmitted -> {
            val newReview = state
                .review
                ?.copy(synchronizing = false)
                ?: ReviewRatingUiState(synchronizing = false)

            state.copy(review = newReview)
        }
    }
}
