
package com.fabrik.form.address

import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.fabrik.form.address.AddressIntent.*

const val ADDRESS_ROUTE = "address"

fun NavGraphBuilder.addressRoute(navController: NavController, showSnackbar: (String) -> Unit) {
    composable(ADDRESS_ROUTE) {
        val viewModel = hiltViewModel<AddressViewModel>()
        val state = viewModel.state.collectAsState().value

        if (state.saveSuccess) {
            showSnackbar("Address saved!")
            navController.popBackStack()
        }

        AddressPane(
            state = state,
            onNameChanged = { viewModel.onEvent(NameChanged(it)) },
            onStreetChanged = { viewModel.onEvent(StreetChanged(it)) },
            onCityChanged = { viewModel.onEvent(CityChanged(it)) },
            onZipChanged = { viewModel.onEvent(ZipChanged(it)) },
            onCountryChanged = { viewModel.onEvent(CountryChanged(it)) },
            onSubmit = { viewModel.onEvent(SubmitClicked) }
        )
    }
}
