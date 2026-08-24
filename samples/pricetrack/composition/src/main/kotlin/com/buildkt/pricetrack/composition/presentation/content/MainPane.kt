package com.buildkt.pricetrack.composition.presentation.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute
import com.buildkt.pricetrack.composition.navigation.priceTrackNavigation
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

    PriceTrackTheme {
        ScreenScaffold(
            modifier = modifier,
            isLoading = state.isAuthenticated == null,
            bottomBar = {
                BottomNavigationBar(
                    selectedTab = state.selectedTab,
                    tabSelected = { tab -> onIntent(MainIntent.TabSelected(tab)) },
                    isUserAuthenticated = state.isAuthenticated ?: false,
                )
            },
            content = {
                if (state.isAuthenticated != null) {
                    NavHost(
                        navController = navController,
                        startDestination = PriceTrackRoute.navGraphRoute,
                        builder = {
                            priceTrackNavigation(
                                isUserAuthenticated = state.isAuthenticated,
                                navController = navController
                            )
                        }
                    )
                }
            }
        )
    }
}
