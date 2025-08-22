package com.fabrik.app.ui.pane.top

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fabrik.app.ui.pane.scheme.colorSchemeSelectorRoute

internal fun NavGraphBuilder.topAppBar(appId: String, navController: NavController) {
    composable(
        route = topAppBarSelectorRoute(),
        arguments = listOf(navArgument(TopBarSelectorAppNameParameter) { type = NavType.StringType })
    ) { backStackEntry ->
        val viewModel = hiltViewModel<TopBarSelectorViewModel>(backStackEntry)
        val uiState by viewModel.state.collectAsStateWithLifecycle()

        TopBarSelectorPane(
            state = uiState,
            onTopBar = { navController.navigate(route = colorSchemeSelectorRoute(appId)) },
        )
    }
}

internal const val TopBarSelectorAppNameParameter = "appId"

internal fun topAppBarSelectorRoute(appId: String = "{$TopBarSelectorAppNameParameter}") = "theme/topbar/$appId"
