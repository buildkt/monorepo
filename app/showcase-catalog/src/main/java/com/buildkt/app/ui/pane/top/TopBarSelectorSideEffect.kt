package com.buildkt.app.ui.pane.top

import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.material3.components.TopAppBar
import com.buildkt.mvi.SideEffect

fun UpdateTopAppBar(repository: TopAppBarRepository, appId: String) = SideEffect<TopBarSelectorUiState, TopBarSelectorIntent> { state ->
    repository.update(appId, topAppBar = if (state.isPrimaryTopBarSelected) TopAppBar.Primary else TopAppBar.Default)

    TopBarSelectorIntent.TopBarSaved
}
