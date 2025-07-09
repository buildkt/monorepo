package com.fabrik.form.review.integration

import kotlinx.coroutines.delay

interface SubmitReviewUseCase {

    suspend operator fun invoke() {
        delay(timeMillis = 2000)
    }
}
