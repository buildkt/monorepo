package com.buildkt.pricetrack.composition

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute
import com.buildkt.pricetrack.composition.navigation.priceTrackNavigation
import com.buildkt.pricetrack.composition.theme.PriceTrackTheme

@Composable
fun PriceTrackApplication(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    PriceTrackTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            NavHost(
                navController = navController,
                startDestination = PriceTrackRoute.navGraphRoute,
                builder = { priceTrackNavigation(navController = navController) }
            )
        }
    }
}
