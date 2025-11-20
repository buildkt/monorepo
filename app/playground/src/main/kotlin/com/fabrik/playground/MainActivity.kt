package com.fabrik.playground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.feature.restaurants.detail.restaurantDetailConfiguration
import com.fabrik.feature.restaurants.detail.restaurantDetailPane
import com.fabrik.feature.restaurants.restaurantsConfiguration
import com.fabrik.feature.restaurants.restaurantsPane
import com.fabrik.mvi.NavigationSideEffect
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { ExtendedMaterialTheme { MainScreen() } }
    }
}

@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val insets = WindowInsets.systemBars.asPaddingValues()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        modifier = modifier.padding(insets),
        startDestination = "restaurants",
        builder = { restaurantAppNavigation(navController) }
    )
}

fun NavGraphBuilder.restaurantAppNavigation(navController: NavController) {
    restaurantsPane(navController, configuration = restaurantsConfiguration(route = "restaurants") {
        sideEffects {
            onRestaurantClicked = NavigationSideEffect { _, _ ->  "restaurant/1" }
        }
    })

    restaurantDetailPane(navController, configuration = restaurantDetailConfiguration(route = "restaurant/{restaurantId}") {

    })
}
