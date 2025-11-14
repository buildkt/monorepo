package com.fabrik.feature.card.number

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.fabrik.mvi.collectNavEventsAndNavigate
//
//fun NavGraphBuilder.cardNumberPane(
//    navController: NavHostController,
//    configuration: CardNumberConfiguration,
//) {
//    composable(route = configuration.route) { entry ->
//        val viewModel = viewModel<CardNumberViewModel>(
//            factory = CardNumberViewModel.Factory(sideEffects = configuration.sideEffects)
//        )
//
//        LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }
//
//        CardNumberPane(
//            state = viewModel.state.collectAsState().value,
//            onIntent = viewModel::onIntent
//            //  onNext = { navController.navigate(route = CardFormRoute.CardExpiry.route) }
//        )
//    }
//}