package com.fabrik.flow.account

import android.app.Activity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.flow.account.presentation.AccountPane
import com.fabrik.flow.account.presentation.AddressListPlaceholderPane
import com.fabrik.form.address.addressScreen
import com.fabrik.form.billinginfo.billingInfoFlow
import com.fabrik.flow.account.presentation.rememberAccountViewModel
import com.fabrik.mvi.collectNavEventsAndNavigate

fun NavGraphBuilder.accountFlow(activity: Activity, navController: NavController) {
    navigation(
        startDestination = AccountRoute,
        route = AccountFlowRoute
    ) {
        // Main screen
        profileMenuScreen(navController)

        // Addresses screens
        addressListScreen(navController)
        addressScreen(navController) {
            presentation {
                route = NewAddressRoute
                topAppBar = { DynamicTopAppBar(title = "New Address") }
            }
        }

        // Edit Profile screen
        billingInfoFlow(activity, navController) {
            presentation {
                route = EditProfileRoute
                topAppBar = { DynamicTopAppBar(title = "Edit Profile") }
            }
        }
    }
}

private fun NavGraphBuilder.profileMenuScreen(navController: NavController) {
    composable(AccountRoute) {
        val viewModel = rememberAccountViewModel()

        LaunchedEffect(key1 = true) {
            viewModel.collectNavEventsAndNavigate(navController)
        }

        AccountPane(
            topBar = { DynamicTopAppBar(title = "Profile") },
            state = viewModel.state.collectAsState().value,
            onIntent = viewModel::onEvent
        )
    }
}

// A placeholder for the screen that will show the list of addresses.
private fun NavGraphBuilder.addressListScreen(navController: NavController) {
    composable(AddressesRoute) {
        // In a real app, this pane would show a list of saved addresses.
        // For now, it just has a button to navigate to the new address screen.
        AddressListPlaceholderPane(
            onAddNewAddress = { navController.navigate(NewAddressRoute) }
        )
    }
}
