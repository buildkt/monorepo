package com.buildkt.pricetrack.composition.presentation.theme

import androidx.compose.runtime.Composable
import com.buildkt.material3.ExtendedMaterialTheme

@Composable
internal fun PriceTrackTheme(
    content: @Composable () -> Unit,
) {
    ExtendedMaterialTheme(
        colorScheme = PriceTrackColorScheme,
        content = content,
    )
}
