package com.fabrik.feature.card

import android.app.Activity
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopBack

fun defaultCardApplicationFormConfiguration(activity: Activity) = cardFormConfiguration(route = CardApplicationFormRoute) {
//    val entryPoint = EntryPointAccessors.fromActivity(
//        activity = activity,
//        entryPoint = BillingInfoEntryPoint::class.java
//    )

    numberPane(route = "card/create/number") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect(route = "card/create/cvv")
        }
    }

    cvvPane(route = "card/create/cvv") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect(route = "card/create/expiry")
            exitPaneWithoutSavingSideEffect = PopBack()
        }
    }

    expiryPane(route = "card/create/expiry") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect(route = "card/create/review")
            exitPaneWithoutSavingSideEffect = PopBack()
        }
    }

    reviewPane(route = "card/create/review") {
        sideEffects {
            exitPaneSideEffect = NavigationSideEffect(route = "TODO")
            exitPaneWithoutSavingSideEffect = PopBack()
        }
    }
}

const val CardApplicationFormRoute = "card/create"