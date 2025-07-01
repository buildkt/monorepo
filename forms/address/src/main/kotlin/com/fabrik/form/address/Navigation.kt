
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
            onNameChanged = { viewModel.process(NameChanged(it)) },
            onStreetChanged = { viewModel.process(StreetChanged(it)) },
            onCityChanged = { viewModel.process(CityChanged(it)) },
            onZipChanged = { viewModel.process(ZipChanged(it)) },
            onCountryChanged = { viewModel.process(CountryChanged(it)) },
            onSubmit = { viewModel.process(SubmitClicked) }
        )
    }
}
