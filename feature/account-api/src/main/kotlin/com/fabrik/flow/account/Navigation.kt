package com.fabrik.flow.account

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.flow.account.presentation.AccountPane
import com.fabrik.flow.account.presentation.AddressListPlaceholderPane
import com.fabrik.feature.address.addressScreen
import com.fabrik.form.billinginfo.billingInfoFlow
import com.fabrik.flow.account.presentation.rememberAccountViewModel
import com.fabrik.feature.address.addressConfiguration
import com.fabrik.form.billinginfo.billingInfoConfiguration
import com.fabrik.mvi.collectNavEventsAndNavigate

fun NavGraphBuilder.accountFlow(navController: NavController, configuration: AccountConfiguration) {
    navigation(
        startDestination = AccountRoute,
        route = configuration.presentation.route
    ) {
        // Main screen
        profileMenuScreen(navController)

        // Addresses screens
        addressListScreen(navController)
        addressScreen(
            navController = navController,
            configuration = addressConfiguration {
                domain {
                    saveAddressUseCase = configuration.domain.saveAddressUseCase
                }

                presentation {
                    route = AddressesRoute
                    topAppBar = configuration.presentation.topAppBar
                }
            })

        // Edit Profile screen
        billingInfoFlow(
            navController,
            configuration = billingInfoConfiguration {
                domain {
                    saveAddressUseCase = configuration.domain.saveBillingInfoAddressUseCase
                    saveBuyerInfoUseCase = configuration.domain.saveBillingInfoBuyerInfoUseCase
                    saveBillingInfoUseCase = configuration.domain.saveBillingInfoUseCase
                }

                presentation {
                    /*
                     * TODO improve DSL
                     *
                     * userInformationScreen {
                     *   route = UserInformationRoute
                     *   topAppBar = { DynamicTopAppBar(title = "User Information") }
                     * }
                     *
                     * addressScreen {
                     *   route = "other path"
                     *   topAppBar = { DynamicTopAppBar(title = "Address") }
                     * }
                     */
                    route = EditProfileRoute
                    topAppBar = configuration.presentation.topAppBar
                }
            }
        )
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
            onIntent = viewModel::onIntent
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
