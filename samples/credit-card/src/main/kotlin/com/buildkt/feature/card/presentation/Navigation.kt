package com.buildkt.feature.card.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.buildkt.feature.card.cvv.cardCvvPane
import com.buildkt.feature.card.expiry.cardExpiryPane
import com.buildkt.feature.card.number.cardNumberPane
import com.buildkt.feature.card.review.cardReviewPane

fun NavGraphBuilder.cardApplicationForm(
    navController: NavHostController,
    configuration: CardFormConfiguration
) {
    navigation(
        route = configuration.route,
        startDestination = configuration.numberPane.route,
    ) {
        cardNumberPane(navController, configuration = configuration.numberPane)
        cardExpiryPane(navController, configuration = configuration.expiryPane)
        cardCvvPane(navController, configuration = configuration.cvvPane)
        cardReviewPane(navController, configuration = configuration.reviewPane)
    }
}
