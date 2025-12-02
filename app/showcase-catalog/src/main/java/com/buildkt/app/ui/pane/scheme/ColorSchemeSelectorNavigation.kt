package com.buildkt.app.ui.pane.scheme

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.buildkt.app.ui.pane.color.colorSelectorRoute

internal fun NavGraphBuilder.colorSchemeSelector(navController: NavController) {
    composable(
        route = colorSchemeSelectorRoute(),
        arguments = listOf(navArgument(ColorSchemeSelectorAppNameParameter) { type = NavType.StringType })
    ) { backStackEntry ->
        val viewModel = hiltViewModel<ColorSchemeSelectorViewModel>(backStackEntry)
        val uiState by viewModel.state.collectAsStateWithLifecycle()

        ColorSchemeSelector(
            state = uiState,
            onBack = {
                navController.navigateUp()
            },
            onFirstColorUpdated = { color ->
                navController.navigate(route = colorSelectorRoute(appId = uiState.appId, colorId = uiState.firstColor.name, color = color.value.toString()))
            },
            onSecondColorUpdated = { color ->
                navController.navigate(route = colorSelectorRoute(appId = uiState.appId, colorId = uiState.secondColor.name, color = color.value.toString()))
            },
            onThirdColorUpdated = { color ->
                navController.navigate(route = colorSelectorRoute(appId = uiState.appId, colorId = uiState.thirdColor.name, color = color.value.toString()))
            },
        )
    }
}

internal const val ColorSchemeSelectorAppNameParameter = "appId"

internal fun colorSchemeSelectorRoute(appId: String = "{$ColorSchemeSelectorAppNameParameter}") = "color_scheme/$appId"
