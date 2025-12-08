package com.buildkt.app.ui.pane.top

import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.material3.components.TopAppBar
import com.buildkt.mvi.Reducer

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
