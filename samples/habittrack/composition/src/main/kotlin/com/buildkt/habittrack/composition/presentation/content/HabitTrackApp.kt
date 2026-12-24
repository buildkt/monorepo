package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.habittrack.composition.navigation.HabitTrackGraph
import com.buildkt.habittrack.composition.navigation.habitTrackNavigation
import com.buildkt.habittrack.composition.presentation.theme.HabitTrackTheme

/** The whole app: the theme around the navigation graph. */
@Composable
fun HabitTrackApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    HabitTrackTheme {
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
