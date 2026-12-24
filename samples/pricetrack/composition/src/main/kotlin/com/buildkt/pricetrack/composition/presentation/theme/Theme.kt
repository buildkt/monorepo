package com.buildkt.pricetrack.composition.presentation.theme

import androidx.compose.runtime.Composable
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.ColorPalettes

/** The Emerald palette. The Android app is light only for now, whatever the system setting. */
@Composable
internal fun PriceTrackTheme(
    content: @Composable () -> Unit,
) {
    ExtendedMaterialTheme(
        palette = ColorPalettes.Emerald,
        darkTheme = false,
        content = content,
    )
}
