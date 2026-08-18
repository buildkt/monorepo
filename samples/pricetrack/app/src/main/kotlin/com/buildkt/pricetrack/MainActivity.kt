package com.buildkt.pricetrack

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.buildkt.mvi.android.CollectNavigationEvents
import com.buildkt.pricetrack.composition.presentation.content.MainEntryPoint
import com.buildkt.pricetrack.composition.presentation.content.MainPane
import com.buildkt.pricetrack.composition.presentation.content.MainReducer
import com.buildkt.pricetrack.composition.presentation.content.MainUiState
import com.buildkt.pricetrack.composition.presentation.content.MainViewModel
import com.buildkt.pricetrack.composition.presentation.content.MainViewModelFactory
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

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
