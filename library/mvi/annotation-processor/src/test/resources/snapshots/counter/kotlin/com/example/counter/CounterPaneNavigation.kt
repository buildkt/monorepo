package com.example.counter

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.android.CollectNavigationEvents
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.TimeTravelOverlay
import com.buildkt.mvi.noOpSideEffect
import dagger.hilt.android.EntryPointAccessors
import kotlin.String
import kotlin.Unit
import kotlinx.coroutines.launch

public fun NavGraphBuilder.counterPane(
  navController: NavController,
  route: String,
  config: CounterConfig.() -> Unit,
) {
  composable(route = route) { backStackEntry ->
     val config = CounterConfig().apply(config)
     val entryPoint = EntryPointAccessors.fromApplication(LocalContext.current, CounterEntryPoint::class.java)
     val hiltSideEffects = entryPoint.getCounterSideEffectMap()
     val dslSideEffects = config.getSideEffects()
     val combinedSideEffects = SideEffectMap<CounterUiState,CounterIntent,NavigationEvent> { intent -> dslSideEffects?.get(intent) ?: hiltSideEffects.get(intent) ?: noOpSideEffect() }

     val resolvedInitialState = config.initialState ?: CounterUiState()
     val viewModel: CounterViewModel = viewModel(factory = CounterViewModelFactory(initialState = resolvedInitialState, reducer = config.reducer, sideEffects = combinedSideEffects, middlewares = config.middlewares))
     val state by viewModel.uiState.collectAsState()

     CollectNavigationEvents(viewModel, navController)

     val counterId = backStackEntry.arguments?.getString("counterId") ?: error("'counterId' argument is required")

     Box(modifier = Modifier.fillMaxSize()) {
         CounterPane(
              state = state,
          onIntent = viewModel::onIntent,
          counterId = counterId
         )

         if (config.timeTravelDebugging?.enableTimeTravelOverlayUi == true) {
             viewModel.getTimeTravelDebugger()?.let { timeTravelDebugger ->
                 val stateHistoryStorage = config.timeTravelDebugging?.stateHistoryStorage
                 Box(
                     modifier = Modifier.fillMaxSize()
                 ) {
                     TimeTravelOverlay(
                         timeTravelDebugger = timeTravelDebugger,
                         modifier = Modifier.padding(16.dp).align(Alignment.BottomStart),
                         saveHistory = { history -> viewModel.viewModelScope.launch { stateHistoryStorage?.saveHistory(history) } }
                     )
                 }
             }
         }
     }
  }
}
