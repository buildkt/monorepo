package com.example.counter

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.navigation.toRoute
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.android.CollectNavigationEvents
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.TimeTravelOverlay
import com.buildkt.mvi.noOpSideEffect
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlin.String
import kotlin.Unit
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/**
 * Gets the `StateStream`s that feed [CounterPane]'s `@MviStream` parameters.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
public interface CounterStreamEntryPoint {
  public fun getTicks(): CounterTicks
}

/**
 * The type-safe navigation route to [CounterPane], generated from its `@NavArgument` parameters.
 */
@Serializable
public data class CounterRoute(
  public val counterId: String,
  public val label: String? = null,
)

/**
 * Registers [CounterPane] as the destination for [CounterRoute]; navigate to it with that route object.
 */
public fun NavGraphBuilder.counterPane(navController: NavController, config: CounterConfig.() -> Unit) {
  composable<CounterRoute> { backStackEntry ->
     val config = CounterConfig().apply(config)
     val entryPoint = EntryPointAccessors.fromApplication(LocalContext.current, CounterEntryPoint::class.java)
     val hiltSideEffects = entryPoint.getCounterSideEffectMap()
     val dslSideEffects = config.getSideEffects()
     val combinedSideEffects = SideEffectMap<CounterUiState,CounterIntent,NavigationEvent> { intent -> dslSideEffects?.get(intent) ?: hiltSideEffects.get(intent) ?: noOpSideEffect() }

     val resolvedInitialState = config.initialState ?: CounterUiState()
     val viewModel: CounterViewModel = viewModel(factory = CounterViewModelFactory(initialState = resolvedInitialState, reducer = config.reducer, sideEffects = combinedSideEffects, middlewares = config.middlewares))
     val state by viewModel.uiState.collectAsState()

     val streamEntryPoint = EntryPointAccessors.fromApplication(LocalContext.current, CounterStreamEntryPoint::class.java)
     val ticks = remember(viewModel) { viewModel.stream("ticks", streamEntryPoint.getTicks()) }

     CollectNavigationEvents(viewModel, navController)

     val route = backStackEntry.toRoute<CounterRoute>()

     Box(modifier = Modifier.fillMaxSize()) {
         CounterPane(
              state = state,
          onIntent = viewModel::onIntent,
          counterId = route.counterId,
          label = route.label,
          ticks = ticks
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
