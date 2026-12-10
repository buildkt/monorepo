package com.buildkt.pricetrack.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListIntent
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListPane
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListReducer
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListUiState
import com.buildkt.pricetrack.feature.supermarketlist.supermarketListSideEffectMap

/**
 * The shared [SupermarketListPane], driven on desktop by `mvi:core`'s [DefaultStateHolder] instead of the generated
 * Android ViewModel: the same reducer and side-effect logic, scoped to the composition.
 *
 * Navigation intents have no destination yet in the spike: back closes the window, the rest are ignored.
 */
@Composable
fun SupermarketListScreen(repository: SupermarketRepository, onNavigateBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val stateHolder = remember(repository) {
        DefaultStateHolder(
            initialState = SupermarketListUiState(),
            reducer = SupermarketListReducer,
            sideEffects = supermarketListSideEffectMap(repository),
            coroutineScope = scope,
        )
    }
    val state by stateHolder.uiState.collectAsState()

    SupermarketListPane(
        state = state,
        onIntent = { intent ->
            when (intent) {
                SupermarketListIntent.NavigateBack -> onNavigateBack()
                else -> stateHolder.onIntent(intent)
            }
        },
    )
}
