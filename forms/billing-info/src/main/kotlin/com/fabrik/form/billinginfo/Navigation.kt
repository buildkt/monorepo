
package com.fabrik.form.billinginfo

import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val BillingInfoRoute = "billingInfo"

fun NavGraphBuilder.billingInfoScreen(onSaved: () -> Unit) {
    composable(BillingInfoRoute) {
        val viewModel: BillingInfoViewModel = hiltViewModel()
        BillingInfoPane(state = viewModel.uiState.collectAsState().value, onIntent = viewModel::handleIntent, onSaved = onSaved)
    }
}

fun NavController.navigateToBillingInfo() {
    navigate(BillingInfoRoute)
}