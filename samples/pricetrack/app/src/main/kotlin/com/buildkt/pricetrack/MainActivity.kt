package com.buildkt.pricetrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.buildkt.mvi.android.CollectNavigationEvents
import com.buildkt.pricetrack.composition.presentation.content.MainEntryPoint
import com.buildkt.pricetrack.composition.presentation.content.MainIntent
import com.buildkt.pricetrack.composition.presentation.content.MainPane
import com.buildkt.pricetrack.composition.presentation.content.MainUiState
import com.buildkt.pricetrack.composition.presentation.content.MainViewModel
import com.buildkt.pricetrack.composition.presentation.content.MainViewModelFactory
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** The emailed link the app was opened with, until the screen takes it. */
    private var openedLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity gets its old intent again: that link was handled already
        if (savedInstanceState == null) openedLink = intent.link()

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val viewModel = viewModel<MainViewModel>(
                factory = MainViewModelFactory(
                    initialState = MainUiState(),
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

            LaunchedEffect(openedLink) {
                openedLink?.let { url ->
                    viewModel.onIntent(MainIntent.LinkOpened(url))
                    openedLink = null
                }
            }

            // Navigating needs the graph, which MainPane creates once the session is known. Until then events wait
            val currentEntry by navController.currentBackStackEntryAsState()
            if (currentEntry != null) {
                CollectNavigationEvents(
                    viewModel = viewModel,
                    navController = navController
                )
            }
            MainPane(
                navController = navController,
                state = state,
                onIntent = { intent -> viewModel.onIntent(intent) }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openedLink = intent.link()
    }
}

private fun Intent.link(): String? = dataString.takeIf { action == Intent.ACTION_VIEW }
