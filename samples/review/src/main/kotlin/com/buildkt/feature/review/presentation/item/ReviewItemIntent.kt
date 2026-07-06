package com.buildkt.feature.review.presentation.item

sealed interface ReviewItemIntent {
    object StartReview : ReviewItemIntent
}
