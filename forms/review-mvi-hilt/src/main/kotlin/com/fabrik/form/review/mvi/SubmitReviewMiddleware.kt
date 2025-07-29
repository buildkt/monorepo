package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewUiState
import com.fabrik.mvi.Middleware
import kotlinx.coroutines.delay

fun submitReviewMiddleware() = Middleware<ReviewUiState<String>, ReviewEvent, ReviewEvent.SubmitReview> { intent ->
    delay(timeMillis = 2000)
    dispatch(intent = ReviewEvent.ReviewSubmitted)
}
