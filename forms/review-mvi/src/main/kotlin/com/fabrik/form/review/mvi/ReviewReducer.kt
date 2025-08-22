package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.form.review.ReviewUiState
import com.fabrik.form.review.ReviewValidator
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun ReviewReducer(reviewValidator: ReviewValidator) = Reducer<ReviewUiState<String>, ReviewEvent> { state, intent->

    when (intent) {
        is ReviewEvent.RatingSelected -> {
            val newReview = state
                .review
                ?.copy(rating = intent.rating)
                ?: ReviewRatingUiState(rating = intent.rating)

            state.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            ).toReducerResult()
        }

        is ReviewEvent.DescriptionChanged -> {
            val newReview = state
                .review
                ?.copy(description = intent.description)
                ?: ReviewRatingUiState(description = intent.description)

            state.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            ).toReducerResult()
        }

        ReviewEvent.SubmitReview -> {
            val newReview = state
                .review
                ?.copy(synchronizing = true)
                ?: ReviewRatingUiState(synchronizing = true)

            state.copy(review = newReview).toReducerResult(sideEffect = SubmitReview)
        }

        ReviewEvent.ReviewSubmitted -> {
            val newReview = state
                .review
                ?.copy(synchronizing = false)
                ?: ReviewRatingUiState(synchronizing = false)

            state.copy(review = newReview).toReducerResult()
        }
    }
}
