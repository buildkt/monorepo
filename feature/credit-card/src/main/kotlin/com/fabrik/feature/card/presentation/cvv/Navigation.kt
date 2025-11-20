package com.fabrik.feature.card.cvv

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.fabrik.mvi.collectNavEventsAndNavigate
//
//fun NavGraphBuilder.cardCvvPane(
//    navController: NavHostController,
//    configuration: CardCvvConfiguration
//) {
//    composable(route = configuration.route) { entry ->
//        val viewModel = viewModel<CardCvvViewModel>(
//            factory = CardCvvViewModel.Factory(sideEffects = configuration.sideEffects)
//        )
//
//        LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }
//
//        SecurityPane(
//            state = viewModel.state.collectAsState().value,
//            onIntent = viewModel::onIntent
//        )
//    }
//}
