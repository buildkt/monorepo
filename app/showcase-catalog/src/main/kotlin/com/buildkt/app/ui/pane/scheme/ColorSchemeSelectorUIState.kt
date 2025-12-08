package com.buildkt.app.ui.pane.scheme

import androidx.compose.ui.graphics.Color

data class ColorSchemeSelectorUIState(
    val appId: String,
    val firstColor: ColorUiState = ColorUiState.Default,
    val secondColor: ColorUiState = ColorUiState.Default,
    val thirdColor: ColorUiState = ColorUiState.Default,
)

data class ColorUiState(
    val color: Color,
    val name: String,
) {

    companion object {
        val Default = ColorUiState(
            color = Color.Unspecified,
            name = "Unspecified",
        )
    }
}