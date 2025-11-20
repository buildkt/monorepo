package com.fabrik.feature.card.expiry

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.fabrik.mvi.collectNavEventsAndNavigate
//
//fun NavGraphBuilder.cardExpiryPane(
//    navController: NavHostController,
//    configuration: ExpiryConfiguration
//) {
//    composable(route = configuration.route) { entry ->
//        val viewModel = viewModel<CardExpiryViewModel>(
//            factory = CardExpiryViewModel.Factory(sideEffects = configuration.sideEffects)
//        )
//
//        LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }
//
//        CardExpiryPane(
//            state = viewModel.state.collectAsState().value,
//            onIntent = viewModel::onIntent
//            // onNext = { navController.navigate(route = CardFormRoute.SecurityCode.route) },
//            //            onBack = { navController.popBackStack() }
//        )
//    }
//}
