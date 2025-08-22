
package com.fabrik.form.address

import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.form.address.AddressIntent.*

const val AddressRoute = "address"

fun NavGraphBuilder.addressRoute(navController: NavController, showSnackbar: (String) -> Unit) {
    composable(AddressRoute) {
        val viewModel = hiltViewModel<AddressViewModel>()
        val state = viewModel.uiState.collectAsState().value

        if (state.saveSuccess) {
            showSnackbar("Address saved!")
            navController.popBackStack()
        }

        AddressPane(
            state = state,
            onNameChanged = { viewModel.handleIntent(NameChanged(it)) },
            onStreetChanged = { viewModel.handleIntent(StreetChanged(it)) },
            onCityChanged = { viewModel.handleIntent(CityChanged(it)) },
            onZipChanged = { viewModel.handleIntent(ZipChanged(it)) },
            onCountryChanged = { viewModel.handleIntent(CountryChanged(it)) },
            onSubmit = { viewModel.handleIntent(SubmitClicked) }
        )
    }
}
