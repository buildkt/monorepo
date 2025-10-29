
package com.fabrik.form.billinginfo

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.address.AddressConfiguration
import com.fabrik.form.address.AddressDomain
import com.fabrik.form.address.AddressPresentation
import com.fabrik.form.address.addressScreen
import com.fabrik.form.billinginfo.domain.SaveBillingInfoAddressUseCase
import com.fabrik.form.billinginfo.presentation.BillingInfoPane
import com.fabrik.form.billinginfo.presentation.BillingInfoViewModel
import com.fabrik.mvi.NavigationEvent

fun NavGraphBuilder.billingInfoFlow(
    navController: NavController
) {
    billingInfoScreen(navController)
    addressScreen(
        navController = navController,
        configuration = AddressConfiguration(
            presentation = AddressPresentation(
                route = BillingInfoAddressRoute,
                topAppBar = { DynamicTopAppBar(title = "Billing Info") }
            ),
            domain = AddressDomain(
                saveAddressUseCase = SaveBillingInfoAddressUseCase()
            )
        ),
    )
}

private fun NavGraphBuilder.billingInfoScreen(
    navController: NavController,
    configuration: BillingInfoConfiguration = BillingInfoConfiguration()
) = composable(route = configuration.presentation.route) {
    val viewModel: BillingInfoViewModel = hiltViewModel()
    val state = viewModel.state.collectAsState().value

    LaunchedEffect(key1 = true) {
        viewModel.navigationEvents.collect { navEvent ->
            when (navEvent) {
                is NavigationEvent.Pop -> navController.popBackStack()
                is NavigationEvent.Route -> navController.navigate(route = navEvent.route)
            }
        }
    }

    BillingInfoPane(
        topBar = configuration.presentation.topAppBar,
        state = state,
        onIntent = viewModel::onEvent
    )
}
