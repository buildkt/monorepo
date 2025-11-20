package com.fabrik.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.fabrik.feature.review.item.reviewItemPane
import com.fabrik.feature.review.rating.reviewRatingPane
import com.fabrik.feature.review.summary.reviewSummaryPane

fun NavGraphBuilder.reviewForm(
    navController: NavHostController,
    configuration: ReviewConfiguration
) {
    navigation(
        route = configuration.route,
        startDestination = configuration.itemPane.route,
    ) {
        reviewItemPane(navController, configuration = configuration.itemPane)
        reviewRatingPane(navController, configuration = configuration.ratingPane)
        reviewSummaryPane(navController, configuration = configuration.summaryPane)
    }
}
