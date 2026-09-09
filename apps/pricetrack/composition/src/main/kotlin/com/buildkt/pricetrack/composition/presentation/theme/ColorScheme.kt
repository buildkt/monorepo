package com.buildkt.pricetrack.composition.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF00C853)
private val Java = Color(0xff26A69A)
private val Blue = Color(0xFF2979FF)

internal val PriceTrackColorScheme: ColorScheme
    @Composable get() = MaterialTheme.colorScheme.copy(
        primary = Green,
        secondary = Java,
        tertiary = Blue,
    )
