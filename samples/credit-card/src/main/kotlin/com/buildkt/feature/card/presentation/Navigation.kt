package com.buildkt.feature.card.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.navigation
import com.buildkt.feature.card.presentation.cvv.cardCvvPane
import com.buildkt.feature.card.presentation.cvv.cardCvvReducer
import com.buildkt.feature.card.presentation.expiry.cardExpiryPane
import com.buildkt.feature.card.presentation.expiry.cardExpiryReducer
import com.buildkt.feature.card.presentation.number.cardNumberPane
import com.buildkt.feature.card.presentation.number.cardNumberReducer
import com.buildkt.feature.card.presentation.review.cardReviewPane
import com.buildkt.feature.card.presentation.review.cardReviewReducer
import com.buildkt.mvi.android.navigateToRoute

fun NavGraphBuilder.cardApplicationFlowNavigation(
    navController: NavController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = CardRoutes.Number.route,
    ) {
        cardNumberPane(navController, route = CardRoutes.Number.route) {
            reducer = cardNumberReducer

            sideEffects {
                cardNumberCompleted = navigateToRoute { _, _ -> CardRoutes.Expiry.route }
            }
        }

        cardExpiryPane(navController, route = CardRoutes.Expiry.route) {
            reducer = cardExpiryReducer

            sideEffects {
                expiryCompleted = navigateToRoute { _, _ -> CardRoutes.Cvv.route }
            }
        }

        cardCvvPane(navController, route = CardRoutes.Cvv.route) {
            reducer = cardCvvReducer

            sideEffects {
                cvvCompleted = navigateToRoute { _, _ -> CardRoutes.Review.route }
            }
        }

        cardReviewPane(navController, route = CardRoutes.Review.route) {
            reducer = cardReviewReducer
        }
    }
}

sealed interface CardRoutes {
    val route: String

    companion object : CardRoutes {
        override val route = "cardApplication"
    }

    data object Number : CardRoutes {
        override val route = "cardApplication/number"
    }

    data object Expiry : CardRoutes {
        override val route = "cardApplication/expiry"
    }

    data object Cvv : CardRoutes {
        override val route = "cardApplication/cvv"
    }

    data object Review : CardRoutes {
        override val route = "cardApplication/review"
    }
}
