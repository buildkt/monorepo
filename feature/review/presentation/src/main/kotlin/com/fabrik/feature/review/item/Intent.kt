package com.fabrik.feature.review.item

sealed interface ReviewItemIntent {

    object StartReview : ReviewItemIntent

}