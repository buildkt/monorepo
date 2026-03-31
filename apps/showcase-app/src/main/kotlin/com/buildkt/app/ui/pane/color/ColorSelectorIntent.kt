package com.buildkt.app.ui.pane.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue

sealed interface ColorSelectorIntent {

    data class ColorChanged(val colorHexValue: TextFieldValue) : ColorSelectorIntent

    data class ValidationSucceeded(val newColor: Color) : ColorSelectorIntent

    data class ValidationFailed(val error: ColorError) : ColorSelectorIntent

    data class SaveColor(val appId: String, val color: Color) : ColorSelectorIntent

    data class ColorSaved(val color: Color) : ColorSelectorIntent

    object ColorSavedConsumed : ColorSelectorIntent
}

sealed interface ColorError {

    object InvalidHexLength : ColorError

    object MalformedColor : ColorError
}
