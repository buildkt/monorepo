//package com.buildkt.app.ui.pane.color
//
//import androidx.compose.ui.graphics.Color
//import com.buildkt.app.data.ColorSchemeRepository
//import com.buildkt.app.ui.pane.color.ColorError.InvalidHexLength
//import com.buildkt.app.ui.pane.color.ColorError.MalformedColor
//import com.buildkt.app.ui.pane.color.ColorSelectorIntent.ColorSaved
//import com.buildkt.app.ui.pane.color.ColorSelectorIntent.ValidationFailed
//import com.buildkt.app.ui.pane.color.ColorSelectorIntent.ValidationSucceeded
//import com.buildkt.mvi.SideEffect
//
//fun validateHexColor(hex: String) = SideEffect<ColorSelectorUIState, ColorSelectorIntent> { state ->
//    when {
//        hex.isLengthInvalid -> ValidationFailed(error = InvalidHexLength)
//        hex.isMalformed -> ValidationFailed(error = MalformedColor)
//        else -> ValidationSucceeded(newColor = hex.toColor())
//    }
//}
//
//fun saveColor(colorSchemeRepository: ColorSchemeRepository) = SideEffect<ColorSelectorUIState, ColorSelectorIntent> { state ->
//    when(state.colorId) {
//        "Primary" -> colorSchemeRepository.updatePrimaryColor(appId = state.appId, color = state.color)
//        "Surface" -> colorSchemeRepository.updateSurfaceColor(appId = state.appId, color = state.color)
//        "On surface" -> colorSchemeRepository.updateOnSurfaceColor(appId = state.appId, color = state.color)
//    }
//
//    ColorSaved(color = state.color)
//}
//
//private val String.isLengthInvalid get() = length != 8 && length != 6
//
//private val String.isMalformed get() = runCatching { toColor() }.isFailure
//
//private fun String.toColor(): Color {
//    return when (length) {
//        /* RGB */ 6 -> {
//            val color = toLong(16).toInt()
//            Color(
//                red = (color shr 16 and 0xFF) / 255f,
//                green = (color shr 8 and 0xFF) / 255f,
//                blue = (color and 0xFF) / 255f,
//                alpha = 1f
//            )
//        }
//        /* ARGB */ 8 -> {
//            val color = toLong(16).toInt()
//            Color(
//                red = (color shr 16 and 0xFF) / 255f,
//                green = (color shr 8 and 0xFF) / 255f,
//                blue = (color and 0xFF) / 255f,
//                alpha = (color shr 24 and 0xFF) / 255f
//            )
//        }
//        else -> throw IllegalArgumentException("Hex color must be in format RRGGBB or AARRGGBB: $this")
//    }
//}
