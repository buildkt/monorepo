package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewUiState
import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

val SubmitReview = SideEffect<ReviewUiState<String>, ReviewEvent> { state ->
    delay(timeMillis = 2000)
    ReviewEvent.ReviewSubmitted
}
