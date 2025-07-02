
package com.fabrik.form.billinginfo

import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.composable
import androidx.hilt.navigation.compose.hiltViewModel

const val BillingInfoRoute = "billingInfo"

fun NavGraphBuilder.billingInfoScreen(onSaved: () -> Unit) {
    composable(BillingInfoRoute) {
        val viewModel: BillingInfoViewModel = hiltViewModel()
        BillingInfoPane(state = viewModel.state.collectAsState().value, onIntent = viewModel::process, onSaved = onSaved)
    }
}

fun NavController.navigateToBillingInfo() {
    navigate(BillingInfoRoute)
}