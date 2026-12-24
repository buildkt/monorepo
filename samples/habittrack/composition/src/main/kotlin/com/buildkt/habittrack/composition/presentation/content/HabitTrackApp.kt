package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.EntryPointAccessors

/** The whole app: [MainPane] with its state. */
@Composable
fun HabitTrackApp(modifier: Modifier = Modifier) {
    val viewModel = viewModel<MainViewModel>(
        factory = MainViewModelFactory(
            initialState = MainUiState(),
            sideEffects = EntryPointAccessors
                .fromApplication(context = LocalContext.current, entryPoint = MainEntryPoint::class.java)
                .getMainSideEffectMap(),
            middlewares = emptyList(),
        )
    )
    val state by viewModel.uiState.collectAsState()

    MainPane(
        state = state,
        onIntent = viewModel::onIntent,
        navController = rememberNavController(),
        modifier = modifier,
    )
}
