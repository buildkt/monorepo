package com.fabrik.app.ui.pane.top

import com.fabrik.material3.components.TopAppBar

sealed interface TopBarSelectorIntent {

    class TopBarSelected(val topAppBar: TopAppBar) : TopBarSelectorIntent

    data class SaveTopBar(val topAppBar: TopAppBar) : TopBarSelectorIntent

    object TopBarSaved : TopBarSelectorIntent
}
