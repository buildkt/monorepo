package com.fabrik.form.review

import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

val SubmitReview = SideEffect<ReviewUiState<String>, ReviewEvent> { state ->
    delay(timeMillis = 2000)
    ReviewEvent.ReviewSubmitted
}
