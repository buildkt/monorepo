package com.buildkt.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.buildkt.feature.review.presentation.item.ReviewItemReducer
import com.buildkt.feature.review.presentation.item.reviewItemPane
import com.buildkt.feature.review.presentation.rating.ReviewRatingReducer
import com.buildkt.feature.review.presentation.rating.reviewRatingPane
import com.buildkt.feature.review.presentation.summary.ReviewSummaryReducer
import com.buildkt.feature.review.presentation.summary.reviewSummaryPane
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute

fun NavGraphBuilder.reviewFlowNavigation(
    navController: NavHostController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = ReviewRoutes.Item.route,
    ) {
        reviewItemPane(navController, route = ReviewRoutes.Item.route) {
            reducer = ReviewItemReducer

            sideEffects {
                startReview = navigateToRoute { _, _ -> ReviewRoutes.Rating.route }
            }
        }

        reviewRatingPane(navController, route = ReviewRoutes.Rating.route) {
            reducer = ReviewRatingReducer

            sideEffects {
                verifyReview = navigateToRoute { _, _ -> ReviewRoutes.Summary.route }
            }
        }
    }

    reviewSummaryPane(navController, route = ReviewRoutes.Summary.route) {
        reducer = ReviewSummaryReducer

        sideEffects {
            changeReview = navigateToEvent(event = NavigationEvent.PopUpTo(route = ReviewRoutes.Item.route))
            reviewSubmitted =
                navigateToEvent(event = NavigationEvent.PopUpTo(route = ReviewRoutes.Item.route, inclusive = true))
        }
    }
}

sealed interface ReviewRoutes {
    val route: String

    companion object : ReviewRoutes {
        override val route = "reviews"
    }

    data object Item : ReviewRoutes {
        override val route = "reviews/item"
    }

    data object Rating : ReviewRoutes {
        override val route = "reviews/rating"
    }

    data object Summary : ReviewRoutes {
        override val route = "reviews/summary"
    }
}
