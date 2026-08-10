package com.buildkt.pricetrack.composition.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.mvi.MviScreen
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
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            when (state.isAuthenticated) {
                true -> NavHost(
                    navController = navController,
                    startDestination = PriceTrackRoute.navGraphRoute,
                    builder = { priceTrackNavigation(isUserAuthenticated = state.isAuthenticated, navController = navController) }
                )
                false -> LoadingIndicator()
            }
        }
    }
}
