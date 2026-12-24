package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.buildkt.habittrack.composition.navigation.HabitTrackGraph
import com.buildkt.habittrack.composition.navigation.habitTrackNavigation
import com.buildkt.habittrack.composition.presentation.theme.HabitTrackTheme
import com.buildkt.mvi.MviScreen

/** The theme the user chose, around the navigation graph. */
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
    LaunchedEffect(Unit) { onIntent(MainIntent.ObserveSettings) }

    if (state.settings != null) {
        HabitTrackTheme(settings = state.settings) {
            // The background behind screen transitions
            Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                NavHost(
                    navController = navController,
                    startDestination = HabitTrackGraph,
                    builder = { habitTrackNavigation(navController = navController) },
                )
            }
        }
    }
}
