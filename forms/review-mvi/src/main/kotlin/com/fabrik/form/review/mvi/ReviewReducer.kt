package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.form.review.ReviewUiState
import com.fabrik.form.review.ReviewValidator
import com.fabrik.mvi.Reducer

class ReviewReducer(private val reviewValidator: ReviewValidator) : Reducer<ReviewUiState<String>, ReviewEvent>() {

    override fun ReviewUiState<String>.reduce(intent: ReviewEvent) = when (intent) {
            is ReviewEvent.RatingSelected -> {
                val newReview = review
                    ?.copy(rating = intent.rating)
                    ?: ReviewRatingUiState(rating = intent.rating)

                copy(
                    errors = reviewValidator.validate(review = newReview),
                    review = newReview
                )
            }

            is ReviewEvent.DescriptionChanged -> {
                val newReview = review
                    ?.copy(description = intent.description)
                    ?: ReviewRatingUiState(description = intent.description)

                copy(
                    errors = reviewValidator.validate(review = newReview),
                    review = newReview
                )
            }

            ReviewEvent.SubmitReview -> {
                val newReview = review
                    ?.copy(synchronizing = true)
                    ?: ReviewRatingUiState(synchronizing = true)

                copy(review = newReview)
            }

            ReviewEvent.ReviewSubmitted -> {
                val newReview = review
                    ?.copy(synchronizing = false)
                    ?: ReviewRatingUiState(synchronizing = false)

                copy(review = newReview)
            }
        }

        override fun sideEffect(state: ReviewUiState<String>, intent: ReviewEvent) = when (intent) {
            ReviewEvent.SubmitReview -> SubmitReview
            else -> null
        }
}
