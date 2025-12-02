package com.buildkt.feature.billinginfo.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.addressPane

fun NavGraphBuilder.billingInfoFlow(
    navController: NavController,
    configuration: BillingInfoConfiguration
) {
    navigation(
        startDestination = configuration.buyerInfoScreen.route,
        route = configuration.route
    ) {
        buyerInfoPane(
            navController = navController,
            configuration = configuration.buyerInfoScreen
        )

        addressPane(
            navController = navController,
            configuration = configuration.addressScreen
        )
    }
}
