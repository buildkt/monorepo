package com.buildkt.app.ui.pane.top

import androidx.compose.ui.graphics.Color

data class TopBarSelectorUiState(
    val appId: String,
    val isDefaultTopBarSelected: Boolean,
    val isPrimaryTopBarSelected: Boolean,
    val isSaved: Boolean = false,
)
