package com.fabrik.feature.review

import android.app.Activity
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopBack

fun defaultReviewConfiguration(activity: Activity) = reviewConfiguration(route = ReviewFormRoute) {
//    val entryPoint = EntryPointAccessors.fromActivity(
//        activity = activity,
//        entryPoint = BillingInfoEntryPoint::class.java
//    )

    itemPane(route = "review/item") {
        sideEffects {
            navigateToStartReview = NavigationSideEffect(route = "review/rating")
        }
    }

    ratingPane(route = "review/rating") {
        sideEffects {
            navigateToVerifyReview = NavigationSideEffect(route = "review/summary")
        }
    }

    summaryPane(route = "review/summary") {
        sideEffects {
            changeReview = PopBack() // TODO
        }
    }
}

const val ReviewFormRoute = "review"