package com.buildkt.app.ui.pane.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.TextFieldValue

data class ColorSelectorUIState(
    val appId: String,
    val colorId: String,
    val color: Color,
    val loading: Boolean = false,
    val error: ColorError? = null,
    val draftColor: TextFieldValue = TextFieldValue(
        text = String.format(format = "%08X", color.toArgb())
    ),
    val isSaved: Boolean = false,
)
