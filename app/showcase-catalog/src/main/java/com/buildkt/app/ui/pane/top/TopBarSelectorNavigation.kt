package com.buildkt.app.ui.pane.top

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.buildkt.material3.components.TopAppBar

internal fun NavGraphBuilder.topAppBar(navController: NavController) {
    composable(
        route = topAppBarSelectorRoute(),
        arguments = listOf(navArgument(TopBarSelectorAppNameParameter) { type = NavType.StringType })
    ) { backStackEntry ->
        val viewModel = hiltViewModel<TopBarSelectorViewModel>(backStackEntry)
        val uiState by viewModel.state.collectAsStateWithLifecycle()

        TopBarSelectorPane(
            state = uiState,
            onTopBarSelected = {
                val intent = TopBarSelectorIntent.TopBarSelected(topAppBar = it)
                viewModel.onIntent(intent)
            },
            onSave = {
                val intent = TopBarSelectorIntent.SaveTopBar(
                    topAppBar = if (uiState.isDefaultTopBarSelected) TopAppBar.Default else TopAppBar.Primary
                )
                viewModel.onIntent(intent)
            },
            onSaved = {
                navController.popBackStack()
            }
        )
    }
}

internal const val TopBarSelectorAppNameParameter = "appId"

internal fun topAppBarSelectorRoute(appId: String = "{$TopBarSelectorAppNameParameter}") = "theme/topbar/$appId"
