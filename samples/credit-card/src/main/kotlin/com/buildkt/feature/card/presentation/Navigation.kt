package com.buildkt.feature.card.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.navigation
import com.buildkt.feature.card.presentation.cvv.cardCvvReducer
import com.buildkt.feature.card.presentation.cvv.cardCvvPane
import com.buildkt.feature.card.presentation.expiry.cardExpiryReducer
import com.buildkt.feature.card.presentation.expiry.cardExpiryPane
import com.buildkt.feature.card.presentation.number.cardNumberReducer
import com.buildkt.feature.card.presentation.number.cardNumberPane
import com.buildkt.feature.card.presentation.review.cardReviewReducer
import com.buildkt.feature.card.presentation.review.cardReviewPane
import com.buildkt.mvi.android.navigateToRoute

fun NavGraphBuilder.cardApplicationFlowNavigation(
    navController: NavController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = CARD_NUMBER_PANE_ROUTE,
    ) {
        cardNumberPane(navController, route = CARD_NUMBER_PANE_ROUTE) {
            reducer = cardNumberReducer

            sideEffects {
                cardNumberCompleted = navigateToRoute { _, _ ->  CARD_EXPIRY_PANE_ROUTE }
            }
        }

        cardExpiryPane(navController, route = CARD_EXPIRY_PANE_ROUTE) {
            reducer = cardExpiryReducer

            sideEffects {
                expiryCompleted = navigateToRoute { _, _ ->  CARD_CVV_PANE_ROUTE }
            }
        }

        cardCvvPane(navController, route = CARD_CVV_PANE_ROUTE) {
            reducer = cardCvvReducer

            sideEffects {
                cvvCompleted = navigateToRoute { _, _ ->  CARD_REVIEW_PANE_ROUTE }
            }
        }

        cardReviewPane(navController, route = CARD_REVIEW_PANE_ROUTE) {
            reducer = cardReviewReducer
        }
    }
}

const val CARD_APPLICATION_ROUTE = "cardApplication"

private const val CARD_NUMBER_PANE_ROUTE = "cardApplication/numberPane"
private const val CARD_EXPIRY_PANE_ROUTE = "cardApplication/expiry"
private const val CARD_CVV_PANE_ROUTE = "cardApplication/cvv"
private const val CARD_REVIEW_PANE_ROUTE = "cardApplication/review"