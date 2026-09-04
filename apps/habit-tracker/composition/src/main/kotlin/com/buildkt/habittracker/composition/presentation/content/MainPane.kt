package com.buildkt.habittracker.composition.presentation.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.mvi.MviScreen
import com.buildkt.habittracker.composition.navigation.HabitTrackerRoute
import com.buildkt.habittracker.composition.navigation.habitTrackerNavigation

@MviScreen(
    uiState = MainUiState::class,
    intent = MainIntent::class,
    generateNavigation = false,
)
@Composable
fun MainPane(
    state: MainUiState,
    onIntent: (MainIntent) -> Unit,
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(MainIntent.ListenSessionUpdates) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        onIntent(MainIntent.RouteChanged(currentRoute))
    }

    ScreenScaffold(
        modifier = modifier,
        isLoading = state.isAuthenticated == null,
        content = {
            if (state.isAuthenticated != null) {
                NavHost(
                    navController = navController,
                    startDestination = HabitTrackerRoute.navGraphRoute
                ) {
                    habitTrackerNavigation(
                        navController = navController,
                        isUserAuthenticated = state.isAuthenticated
                    )
                }
            }
        }
    )
}
