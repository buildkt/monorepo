//package com.buildkt.app.ui.pane.settings
//
//import androidx.compose.runtime.getValue
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.navigation.NavController
//import androidx.navigation.NavGraphBuilder
//import androidx.navigation.NavType
//import androidx.navigation.compose.composable
//import androidx.navigation.navArgument
//import com.buildkt.app.ui.pane.scheme.colorSchemeSelectorRoute
//import com.buildkt.app.ui.pane.top.topAppBarSelectorRoute
//
//internal fun NavGraphBuilder.settings(navController: NavController) {
//    composable(
//        route = settingsRoute(),
//        arguments = listOf(navArgument(SettingsAppNameParameter) { type = NavType.StringType })
//    ) { backStackEntry ->
//        val viewModel = hiltViewModel<SettingsViewModel>(backStackEntry)
//        val uiState by viewModel.state.collectAsStateWithLifecycle()
//
//        SettingsPane(
//            state = uiState,
//            onColors = { navController.navigate(route = colorSchemeSelectorRoute(appId = uiState.appId)) },
//            onTopbar = { navController.navigate(route = topAppBarSelectorRoute(appId = uiState.appId)) },
//            onTypography = { },
//        )
//    }
//}
//
//internal const val SettingsAppNameParameter = "appId"
//
//internal fun settingsRoute(appId: String = "{$SettingsAppNameParameter}") = "settings/$appId"
