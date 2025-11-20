package com.fabrik.feature.review

import android.app.Activity
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopBackSideEffect

fun defaultReviewConfiguration(activity: Activity) = reviewConfiguration(route = ReviewFormRoute) {
//    val entryPoint = EntryPointAccessors.fromActivity(
//        activity = activity,
//        entryPoint = BillingInfoEntryPoint::class.java
//    )

    itemPane(route = "review/item") {
        sideEffects {
            navigateToStartReview = NavigationSideEffect { _, _ -> "review/rating" }
        }
    }

    ratingPane(route = "review/rating") {
        sideEffects {
            navigateToVerifyReview = NavigationSideEffect { _, _ -> "review/summary" }
        }
    }

    summaryPane(route = "review/summary") {
        sideEffects {
            changeReview = PopBackSideEffect()
        }
    }
}

const val ReviewFormRoute = "review"