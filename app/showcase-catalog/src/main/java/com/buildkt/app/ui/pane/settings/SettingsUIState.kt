package com.buildkt.app.ui.pane.settings

import androidx.compose.ui.graphics.Color

data class SettingsUIState(
    val appId: String,
    val firstColor: Color = Color.Unspecified,
    val secondColor: Color = Color.Unspecified,
    val thirdColor: Color = Color.Unspecified,
)
