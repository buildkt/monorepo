package com.buildkt.pricetrack.composition.presentation.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.composition.navigation.PriceTrackGraph
import com.buildkt.pricetrack.composition.navigation.priceTrackNavigation
import com.buildkt.pricetrack.composition.navigation.topLevelTab
import com.buildkt.pricetrack.composition.presentation.component.BottomNavigationBar
import com.buildkt.pricetrack.composition.presentation.theme.PriceTrackTheme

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
    LaunchedEffect(key1 = Unit) { onIntent(MainIntent.ListenSessionUpdates) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val topLevelTab = navBackStackEntry?.destination.topLevelTab()

    LaunchedEffect(topLevelTab) {
        onIntent(MainIntent.DestinationChanged(tab = topLevelTab))
    }

    PriceTrackTheme {
        ScreenScaffold(
            modifier = modifier,
            isLoading = state.isAuthenticated == null,
            bottomBar = {
                if (state.showBottomBar) {
                    BottomNavigationBar(
                        selectedTab = state.selectedTab,
                        tabSelected = { tab -> onIntent(MainIntent.TabSelected(tab)) },
                    )
                }
            },
            content = {
                if (state.isAuthenticated != null) {
                    NavHost(
                        navController = navController,
                        startDestination = PriceTrackGraph,
                        builder = {
                            priceTrackNavigation(
                                isUserAuthenticated = state.isAuthenticated,
                                selectedTab = state.selectedTab,
                                navController = navController
                            )
                        }
                    )
                }
            }
        )
    }
}
