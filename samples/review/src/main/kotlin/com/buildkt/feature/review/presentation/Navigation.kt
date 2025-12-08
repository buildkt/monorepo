package com.buildkt.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.buildkt.feature.review.presentation.item.reviewItemPane
import com.buildkt.feature.review.presentation.item.reviewItemReducer
import com.buildkt.feature.review.presentation.rating.reviewRatingPane
import com.buildkt.feature.review.presentation.rating.reviewRatingReducer
import com.buildkt.feature.review.presentation.summary.reviewSummaryPane
import com.buildkt.feature.review.presentation.summary.reviewSummaryReducer
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigate
import com.buildkt.mvi.android.routeTo

fun NavGraphBuilder.reviewFlowNavigation(
    navController: NavHostController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = REVIEW_ITEM_ROUTE,
    ) {
        reviewItemPane(navController, route = REVIEW_ITEM_ROUTE) {
            middlewares + LogMiddleware()

            reducer = reviewItemReducer

            sideEffects {
                startReview = routeTo { _, _ -> REVIEW_RATING_ROUTE }
            }
        }

        reviewRatingPane(navController, route = REVIEW_RATING_ROUTE) {
            middlewares + LogMiddleware()

            reducer = reviewRatingReducer

            sideEffects {
                verifyReview = routeTo { _, _ -> REVIEW_SUMMARY_FLOW_ROUTE }
            }
        }
    }

    reviewSummaryPane(navController, route = REVIEW_SUMMARY_FLOW_ROUTE) {
        middlewares + LogMiddleware()

        reducer = reviewSummaryReducer

        sideEffects {
            changeReview = navigate(event = NavigationEvent.PopUpTo(route = REVIEW_ITEM_ROUTE))
            reviewSubmitted = navigate(event = NavigationEvent.PopUpTo(route = REVIEW_ITEM_ROUTE, inclusive = true))
        }
    }
}

const val REVIEW_FLOW_ROUTE = "reviews"

private const val REVIEW_ITEM_ROUTE = "reviews/item"
private const val REVIEW_RATING_ROUTE = "reviews/rating"
private const val REVIEW_SUMMARY_FLOW_ROUTE = "reviews/summary"
