package com.buildkt.material3.tokens

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Private base colors used to define the custom color schemes.
private val PrimaryLight = Color(0xFF6750A4)
private val SecondaryLight = Color(0xFF625B71)
private val TertiaryLight = Color(0xFF7D5260)

private val PrimaryDark = Color(0xFFD0BCFF)
private val SecondaryDark = Color(0xFFCCC2DC)
private val TertiaryDark = Color(0xFFEFB8C8)

/**
 * The dark color scheme for the buildkt design system.
 *
 * This is used by `ExtendedMaterialTheme` when the system is in dark mode and dynamic color is disabled.
 * It is marked as `internal` as it should only be accessed via the theme.
 */
internal val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
)

/**
 * The light color scheme for the buildkt design system.
 *
 * This is used by `ExtendedMaterialTheme` when the system is not in dark mode and dynamic color is disabled.
 * It is marked as `internal` as it should only be accessed via the theme.
 */
internal val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    secondary = SecondaryLight,
    tertiary = TertiaryLight,
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
)
