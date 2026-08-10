package com.buildkt.pricetrack.composition.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.composition.R
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute
import com.buildkt.pricetrack.composition.navigation.priceTrackNavigation
import com.buildkt.pricetrack.composition.theme.PriceTrackTheme

@MviScreen(
    uiState = MainUiState::class,
    intent = MainIntent::class,
)
@Composable
fun MainPane(
    state: MainUiState,
    onIntent: (MainIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    LaunchedEffect(key1 = Unit) { onIntent(MainIntent.ListenSessionUpdates) }

    PriceTrackTheme {
        ScreenScaffold(
            modifier = modifier,
            bottomBar = {
                BottomNavigationBar(
                    navigationBarItem1 = {
                        NavigationBarItem(
                            onClick = { onIntent(MainIntent.TabSelected(tab = MainTab.Products)) },
                            label = stringResource(id = R.string.price_track_app_tab_products),
                            icon = Icons.Outlined.Home,
                            selected = state.selectedTab == MainTab.Products
                        )
                    },
                    navigationBarItem2 = {
                        NavigationBarItem(
                            onClick = { onIntent(MainIntent.TabSelected(tab = MainTab.Account)) },
                            label = stringResource(id = R.string.price_track_app_tab_account),
                            icon = Icons.Outlined.Person,
                            selected = state.selectedTab == MainTab.Account
                        )
                    },
                    navigationBarItem3 = {}
                )
            },
            content = {
                when (state.isAuthenticated) {
                    true -> NavHost(
                        navController = navController,
                        startDestination = PriceTrackRoute.navGraphRoute,
                        builder = {
                            priceTrackNavigation(
                                isUserAuthenticated = state.isAuthenticated,
                                navController = navController
                            )
                        }
                    )

                    false -> LoadingIndicator()
                }
            }
        )
    }
}
