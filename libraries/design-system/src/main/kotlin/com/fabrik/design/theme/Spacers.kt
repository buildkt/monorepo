package com.fabrik.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacers(
    val none: Dp,
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
)

val MaterialTheme.spacers: Spacers
    @Composable get() = LocalSpacers.current

val LocalSpacers = staticCompositionLocalOf { DefaultSpacers }

val DefaultSpacers = Spacers(
    none = 0.dp,
    extraSmall = 4.dp,
    small = 8.dp,
    medium = 16.dp,
    large = 32.dp,
    extraLarge = 48.dp,
)
