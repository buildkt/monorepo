package com.fabrik.form.address

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.form.address.presentation.AddressPane
import com.fabrik.form.address.presentation.rememberAddressViewModel
import com.fabrik.mvi.collectNavEventsAndNavigate

fun NavGraphBuilder.addressScreen(
    navController: NavController,
    addressConfiguration: AddressConfigurationBuilder.() -> Unit = defaultAddressConfiguration,
) {
    val configuration = AddressConfigurationBuilder().apply(block = addressConfiguration).build()

    composable(route = configuration.presentation.route) {
        val viewModel = rememberAddressViewModel(
            saveAddressUseCase = configuration.domain.saveAddressUseCase
        )

        LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }

        AddressPane(
            topBar = configuration.presentation.topAppBar,
            state = viewModel.state.collectAsState().value,
            onIntent = viewModel::onEvent
        )
    }
}
