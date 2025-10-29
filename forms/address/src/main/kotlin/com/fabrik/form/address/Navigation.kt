
package com.fabrik.form.address

import android.app.Activity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.form.address.presentation.AddressPane
import com.fabrik.form.address.presentation.AddressViewModel
import com.fabrik.form.address.presentation.ViewModelFactoryProvider
import com.fabrik.mvi.NavigationEvent
import dagger.hilt.android.EntryPointAccessors

fun NavGraphBuilder.addressScreen(
    navController: NavController,
    configuration: AddressConfiguration = AddressConfiguration(),
) {
    composable(route = configuration.presentation.route) {
        val viewModel = viewModel<AddressViewModel>(
            factory = AddressViewModel.provideFactory(
                factory = EntryPointAccessors
                    .fromActivity(
                        activity = LocalContext.current as Activity,
                        entryPoint = ViewModelFactoryProvider::class.java
                    )
                    .addressViewModelFactory(),
                saveAddressUseCase = configuration.domain.saveAddressUseCase
            )
        )
        val state = viewModel.state.collectAsState().value

        LaunchedEffect(key1 = true) {
            viewModel.navigationEvents.collect { navEvent ->
                when (navEvent) {
                    is NavigationEvent.Pop -> navController.popBackStack()
                    is NavigationEvent.Route -> navController.navigate(route = navEvent.route)
                }
            }
        }

        AddressPane(
            topBar = configuration.presentation.topAppBar,
            state = state,
            onIntent = viewModel::onEvent
        )
    }
}
