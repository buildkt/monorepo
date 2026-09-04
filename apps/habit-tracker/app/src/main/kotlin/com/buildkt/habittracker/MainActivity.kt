package com.buildkt.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.buildkt.habittracker.composition.presentation.content.MainEntryPoint
import com.buildkt.habittracker.composition.presentation.content.MainPane
import com.buildkt.habittracker.composition.presentation.content.MainReducer
import com.buildkt.habittracker.composition.presentation.content.MainUiState
import com.buildkt.habittracker.composition.presentation.content.MainViewModel
import com.buildkt.habittracker.composition.presentation.content.MainViewModelFactory
import com.buildkt.mvi.android.CollectNavigationEvents
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val viewModel = viewModel<MainViewModel>(
                factory = MainViewModelFactory(
                    initialState = MainUiState(),
                    reducer = MainReducer,
                    sideEffects = EntryPointAccessors
                        .fromApplication(
                            context = LocalContext.current,
                            entryPoint = MainEntryPoint::class.java
                        )
                        .getMainSideEffectMap(),
                    middlewares = emptyList()
                )
            )
            val state by viewModel.uiState.collectAsState()

            CollectNavigationEvents(
                viewModel = viewModel,
                navController = navController
            )
            MainPane(
                navController = navController,
                state = state,
                onIntent = { intent -> viewModel.onIntent(intent) }
            )
        }
    }
}
