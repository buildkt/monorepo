package com.buildkt.feature.card.review

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.buildkt.mvi.collectNavEventsAndNavigate
//
//fun NavGraphBuilder.cardReviewPane(
//    navController: NavHostController,
//    configuration: CardReviewConfiguration,
//) {
//    composable(route = configuration.route) { entry ->
//        val viewModel = viewModel<CardReviewViewModel>(
//            factory = CardReviewViewModel.Factory(sideEffects = configuration.sideEffects)
//        )
//
//        LaunchedEffect(key1 = true) { viewModel.collectNavEventsAndNavigate(navController) }
//
//        CardReviewPane(
//            state = viewModel.state.collectAsState().value,
//            onIntent = viewModel::onIntent
//            // onFinish = {
//            //                cardViewModel.onIntent(CardFormIntent.ResetForm)
//            //
//            //                navController.popBackStack(CardFormRoute.CardNumber.route, false)
//            //            },
//            //            onBack = { navController.popBackStack() }
//        )
//    }
//}
