package com.buildkt.app.ui.pane.color

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

internal fun NavGraphBuilder.colorSelector(navController: NavController) {
    composable(
        route = colorSelectorRoute(),
        arguments = listOf(
            navArgument(ColorSelectorAppIdParameter) { type = NavType.StringType },
            navArgument(ColorSelectorColorParameter) { type = NavType.StringType },
        )
    ) { backStackEntry ->
        val viewModel = hiltViewModel<ColorSelectorViewModel>(backStackEntry)
        val uiState by viewModel.state.collectAsStateWithLifecycle()

        ColorInputPane(
            state = uiState,
            onBack = {
                navController.navigateUp()
            },
            onColorUpdated = {
                viewModel.onIntent(ColorSelectorIntent.ColorChanged(colorHexValue = it))
            },
            onSave = {
                viewModel.onIntent(ColorSelectorIntent.SaveColor(appId = uiState.appId, color = it))
            },
            onSaved = {
                viewModel.onIntent(ColorSelectorIntent.ColorSavedConsumed)
                navController.navigateUp()
            },
        )
    }
}

internal const val ColorSelectorAppIdParameter = "appId"
internal const val ColorSelectorColorIdParameter = "colorId"
internal const val ColorSelectorColorParameter = "color"

internal fun colorSelectorRoute(appId: String, colorId: String, color: String) =
    "color_input/$appId/$colorId/$color"

private fun colorSelectorRoute() = colorSelectorRoute(
    appId = "{$ColorSelectorAppIdParameter}",
    colorId = "{$ColorSelectorColorIdParameter}",
    color = "{$ColorSelectorColorParameter}"
)
