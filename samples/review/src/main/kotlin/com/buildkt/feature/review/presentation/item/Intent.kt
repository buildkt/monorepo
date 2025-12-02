package com.buildkt.feature.review.presentation.item

import com.buildkt.mvi.WithSideEffect

sealed interface ReviewItemIntent {
    @WithSideEffect
    object StartReview : ReviewItemIntent

}