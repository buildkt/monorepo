package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewSideEffect
import com.fabrik.form.review.ReviewUiState
import com.fabrik.mvi.SideEffectHandler
import kotlinx.coroutines.delay

class ReviewSideEffectHandler: SideEffectHandler<ReviewUiState<String>, ReviewEvent, ReviewSideEffect> {

    override suspend fun handle(state: ReviewUiState<String>, effect: ReviewSideEffect, onNewIntent: (ReviewEvent) -> Unit) {
        when (effect) {
            ReviewSideEffect.SubmitReview -> {
                delay(timeMillis = 2000)
                onNewIntent(ReviewEvent.ReviewSubmitted)
            }
        }
    }
}