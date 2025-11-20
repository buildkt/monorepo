package com.fabrik.feature.review.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.feature.review.item.ReviewItemConfiguration
import com.fabrik.feature.review.rating.ReviewRatingConfiguration
import com.fabrik.feature.review.summary.ReviewSummaryConfiguration

@GenerateConfigurationDsl
data class ReviewConfiguration(
    val route: String,
    val itemPane: ReviewItemConfiguration,
    val ratingPane: ReviewRatingConfiguration,
    val summaryPane: ReviewSummaryConfiguration,
)
