package com.fabrik.app.ui.pane.top

import com.fabrik.app.data.TopAppBarRepository
import com.fabrik.material3.components.TopAppBar
import com.fabrik.mvi.SideEffect

fun UpdateTopAppBar(repository: TopAppBarRepository, appId: String) = SideEffect<TopBarSelectorUiState, TopBarSelectorIntent> { state ->
    repository.update(appId, topAppBar = if (state.isPrimaryTopBarSelected) TopAppBar.Primary else TopAppBar.Default)

    TopBarSelectorIntent.TopBarSaved
}
