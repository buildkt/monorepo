package com.fabrik.feature.card

import android.app.Activity
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopBackSideEffect

fun defaultCardApplicationFormConfiguration(activity: Activity) = cardFormConfiguration(route = CardApplicationFormRoute) {
//    val entryPoint = EntryPointAccessors.fromActivity(
//        activity = activity,
//        entryPoint = BillingInfoEntryPoint::class.java
//    )

    numberPane(route = "card/create/number") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect { _, _ -> "card/create/cvv" }
        }
    }

    cvvPane(route = "card/create/cvv") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect { _, _ ->  "card/create/expiry" }
            exitPaneWithoutSavingSideEffect = PopBackSideEffect()
        }
    }

    expiryPane(route = "card/create/expiry") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect { _, _ -> "card/create/review" }
            exitPaneWithoutSavingSideEffect = PopBackSideEffect()
        }
    }

    reviewPane(route = "card/create/review") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect { _, _ -> "TODO" }
            exitPaneWithoutSavingSideEffect = PopBackSideEffect()
        }
    }
}

const val CardApplicationFormRoute = "card/create"