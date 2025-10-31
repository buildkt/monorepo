package com.fabrik.form.billinginfo

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.address.AddressConfiguration
import com.fabrik.form.address.AddressDomain
import com.fabrik.form.address.AddressPresentation
import com.fabrik.form.address.SavedAddressId
import com.fabrik.form.address.addressScreen
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoAddressUseCase
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.SaveBillingInfo
import com.fabrik.form.billinginfo.presentation.BillingInfoPane
import com.fabrik.form.billinginfo.presentation.rememberBillingInfoViewModel
import com.fabrik.mvi.collectNavEventsAndNavigate

fun NavGraphBuilder.billingInfoFlow(
    navController: NavController
) {
    billingInfoScreen(navController)
    addressScreen(
        navController = navController,
        configuration = AddressConfiguration(
            presentation = AddressPresentation(
                route = BillingInfoAddressRoute,
                topAppBar = { DynamicTopAppBar(title = "Billing Info") },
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
) = composable(route = configuration.presentation.route) { backStackEntry ->
    val viewModel = rememberBillingInfoViewModel(
        saveBuyerInfoUseCase = configuration.domain.saveBuyerInfoUseCase,
        saveBillingInfoUseCase = configuration.domain.saveBillingInfoUseCase
    )

    val savedAddressId = backStackEntry.savedStateHandle.get<String?>(SavedAddressId)

    LaunchedEffect(savedAddressId) {
        if (savedAddressId != null) {
            viewModel.onEvent(SaveBillingInfo(addressId = savedAddressId))
            // Important: Clear the result from the state handle so this doesn't trigger again on configuration change
            backStackEntry.savedStateHandle.remove<String>(key = SavedAddressId)
        }
    }

    LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }

    BillingInfoPane(
        topBar = configuration.presentation.topAppBar,
        state = viewModel.state.collectAsState().value,
        onIntent = viewModel::onEvent
    )
}
