package com.buildkt.habittrack.composition.presentation.theme

import androidx.compose.runtime.Composable
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.ColorPalettes

/** The Ocean palette, in light or dark as the system is set. */
@Composable
internal fun HabitTrackTheme(content: @Composable () -> Unit) {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean, content = content)
}
