package com.buildkt.pricetrack

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.buildkt.pricetrack.composition.presentation.MainEntryPoint
import com.buildkt.pricetrack.composition.presentation.MainPane
import com.buildkt.pricetrack.composition.presentation.MainReducer
import com.buildkt.pricetrack.composition.presentation.MainUiState
import com.buildkt.pricetrack.composition.presentation.MainViewModel
import com.buildkt.pricetrack.composition.presentation.MainViewModelFactory
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val entryPoint = EntryPointAccessors.fromApplication(
                context = LocalContext.current,
                entryPoint = MainEntryPoint::class.java
            )
            val viewModel = viewModel<MainViewModel>(
                factory = MainViewModelFactory(
                    initialState = MainUiState(),
                    reducer = MainReducer,
                    sideEffects = entryPoint.getMainSideEffectMap(),
                    middlewares = emptyList()
                )
            )
            val state by viewModel.uiState.collectAsState()

            MainPane(state = state, onIntent = { intent -> viewModel.onIntent(intent) })
        }
    }
}
