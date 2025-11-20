package com.fabrik.feature.review.presentation.item

sealed interface ReviewItemIntent {

    object StartReview : ReviewItemIntent

}