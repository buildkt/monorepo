package com.fabrik.app.ui.pane.top

import com.fabrik.app.data.TopAppBarRepository
import com.fabrik.material3.components.TopAppBar
import com.fabrik.mvi.Reducer

class TopBarSelectorReducer(private val repository: TopAppBarRepository) : Reducer<TopBarSelectorUiState, TopBarSelectorIntent>() {

    override fun TopBarSelectorUiState.reduce(intent: TopBarSelectorIntent) = when (intent) {
        is TopBarSelectorIntent.TopBarSelected -> copy(
            isDefaultTopBarSelected = intent.topAppBar == TopAppBar.Default,
            isPrimaryTopBarSelected = intent.topAppBar == TopAppBar.Primary,
        )
        is TopBarSelectorIntent.SaveTopBar -> this
        TopBarSelectorIntent.TopBarSaved -> copy(isSaved = true)
    }

    override fun sideEffect(state: TopBarSelectorUiState, intent: TopBarSelectorIntent) = when (intent) {
        is TopBarSelectorIntent.TopBarSelected -> null
        is TopBarSelectorIntent.SaveTopBar -> UpdateTopAppBar(repository, appId = state.appId)
        TopBarSelectorIntent.TopBarSaved -> null
    }
}
