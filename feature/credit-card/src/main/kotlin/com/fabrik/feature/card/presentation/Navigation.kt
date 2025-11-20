package com.fabrik.feature.card.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.fabrik.feature.card.cvv.cardCvvPane
import com.fabrik.feature.card.expiry.cardExpiryPane
import com.fabrik.feature.card.number.cardNumberPane
import com.fabrik.feature.card.review.cardReviewPane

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
