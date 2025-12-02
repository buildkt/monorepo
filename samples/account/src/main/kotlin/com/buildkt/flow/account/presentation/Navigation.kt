package com.buildkt.flow.account.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.buildkt.feature.address.addressPane
import com.buildkt.feature.billinginfo.buyerInfoPane

fun NavGraphBuilder.accountFlow(
    navController: NavController,
    configuration: AccountConfiguration
) {
    navigation(
        startDestination = configuration.profileScreen.route,
        route = configuration.route
    ) {
        // Main screen
        profilePane(navController, configuration = configuration.profileScreen)

        // Addresses screens
        addressListScreen(navController)
        addressPane(navController, configuration = configuration.addressScreen)

        // Edit Profile screen
        buyerInfoPane(navController, configuration = configuration.editProfileScreen)
    }
}

// A placeholder for the screen that will show the list of addresses.
private fun NavGraphBuilder.addressListScreen(navController: NavController) {
    composable(AddressesRoute) {

        AddressListPlaceholderPane(
            onAddNewAddress = { navController.navigate("profile/new_address") }
        )
    }
}

const val AddressesRoute = "profile/addresses"
const val EditProfileRoute = "profile/edit"