package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.buildkt.habittrack.composition.navigation.HabitTrackGraph
import com.buildkt.habittrack.composition.navigation.habitTrackNavigation
import com.buildkt.habittrack.composition.navigation.tab
import com.buildkt.mvi.android.CollectNavigationEvents
import dagger.hilt.android.EntryPointAccessors

/** The whole app: [MainPane] with its state, around the navigation graph. */
@Composable
fun HabitTrackApp(modifier: Modifier = Modifier) {
    val viewModel = viewModel<MainViewModel>(
        factory = MainViewModelFactory(
            initialState = MainUiState(),
            sideEffects = EntryPointAccessors
                .fromApplication(context = LocalContext.current, entryPoint = MainEntryPoint::class.java)
                .getMainSideEffectMap(),
            middlewares = emptyList(),
        )
    )
    val state by viewModel.uiState.collectAsState()

    val navController = rememberNavController()
    CollectNavigationEvents(viewModel = viewModel, navController = navController)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val tab = backStackEntry?.destination?.tab()
    LaunchedEffect(viewModel, tab) { viewModel.onIntent(MainIntent.DestinationChanged(tab = tab)) }

    MainPane(state = state, onIntent = viewModel::onIntent, modifier = modifier) {
        NavHost(
            navController = navController,
            startDestination = HabitTrackGraph,
            builder = { habitTrackNavigation(navController = navController) },
        )
    }
}
