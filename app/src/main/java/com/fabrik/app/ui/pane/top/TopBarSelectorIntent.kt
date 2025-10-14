package com.fabrik.app.ui.pane.top

import com.fabrik.design.component.TopAppBar

sealed interface TopBarSelectorIntent {

    class TopBarSelected(val topAppBar: TopAppBar) : TopBarSelectorIntent

    data class Save(val topAppBar: TopAppBar) : TopBarSelectorIntent
}
