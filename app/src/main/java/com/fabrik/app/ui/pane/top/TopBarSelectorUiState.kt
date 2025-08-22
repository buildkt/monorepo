package com.fabrik.app.ui.pane.top

import androidx.compose.ui.graphics.Color

data class TopBarSelectorUiState(
    val appId: String,
    val firstColor: Color = Color.Unspecified,
    val secondColor: Color = Color.Unspecified,
    val thirdColor: Color = Color.Unspecified,
)
