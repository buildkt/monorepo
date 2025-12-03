package com.buildkt.feature.review.presentation.item

import com.buildkt.mvi.TriggersSideEffect

sealed interface ReviewItemIntent {
    @TriggersSideEffect
    object StartReview : ReviewItemIntent

}