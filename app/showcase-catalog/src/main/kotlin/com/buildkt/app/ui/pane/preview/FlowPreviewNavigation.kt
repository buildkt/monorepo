package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable

const val FlowPreviewRoute = "flowPreview"

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.previewsScreen(navController: NavHostController) {
    composable(FlowPreviewRoute) { backStackEntry ->
        val viewModel = hiltViewModel<FlowPreviewViewModel>(backStackEntry)
        val uiState by viewModel.state.collectAsStateWithLifecycle()

        FlowsPreviewPane(uiState, onLaunch = { route -> navController.navigate(route) })
    }
}
