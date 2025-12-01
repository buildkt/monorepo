package com.fabrik.feature.review.presentation.item

import com.fabrik.mvi.WithSideEffect

sealed interface ReviewItemIntent {
    @WithSideEffect
    object StartReview : ReviewItemIntent

}