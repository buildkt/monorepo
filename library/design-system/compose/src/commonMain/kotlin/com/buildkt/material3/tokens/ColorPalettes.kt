package com.buildkt.material3.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * A set of colors an app can offer as a theme: the same identity in light and in dark mode.
 *
 * @property light The scheme for light mode.
 * @property dark The scheme for dark mode.
 */
@Immutable
data class ColorPalette(val light: ColorScheme, val dark: ColorScheme)

/** The ready-made palettes, to use with `ExtendedMaterialTheme(palette = …)`. */
object ColorPalettes {

    /** Blue, with teal accents. */
    val Ocean = ColorPalette(
        light = lightColorScheme(
            primary = Color(0xFF0061A4),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD1E4FF),
            onPrimaryContainer = Color(0xFF001D36),
            inversePrimary = Color(0xFF9ECAFF),
            secondary = Color(0xFF535F70),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD7E3F7),
            onSecondaryContainer = Color(0xFF101C2B),
            tertiary = Color(0xFF006874),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFF97F0FF),
            onTertiaryContainer = Color(0xFF001F24),
            background = Color(0xFFF8F9FF),
            onBackground = Color(0xFF191C20),
            surface = Color(0xFFF8F9FF),
            onSurface = Color(0xFF191C20),
            surfaceVariant = Color(0xFFDFE2EB),
            onSurfaceVariant = Color(0xFF43474E),
            surfaceTint = Color(0xFF0061A4),
            inverseSurface = Color(0xFF2E3135),
            inverseOnSurface = Color(0xFFEFF0F7),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            outline = Color(0xFF73777F),
            outlineVariant = Color(0xFFC3C7CF),
            surfaceBright = Color(0xFFF8F9FF),
            surfaceDim = Color(0xFFD8DAE0),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF2F3FA),
            surfaceContainer = Color(0xFFECEEF4),
            surfaceContainerHigh = Color(0xFFE6E8EE),
            surfaceContainerHighest = Color(0xFFE1E2E8),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF9ECAFF),
            onPrimary = Color(0xFF003258),
            primaryContainer = Color(0xFF00497D),
            onPrimaryContainer = Color(0xFFD1E4FF),
            inversePrimary = Color(0xFF0061A4),
            secondary = Color(0xFFBBC7DB),
            onSecondary = Color(0xFF253140),
            secondaryContainer = Color(0xFF3B4858),
            onSecondaryContainer = Color(0xFFD7E3F7),
            tertiary = Color(0xFF4FD8EB),
            onTertiary = Color(0xFF00363D),
            tertiaryContainer = Color(0xFF004F58),
            onTertiaryContainer = Color(0xFF97F0FF),
            background = Color(0xFF111418),
            onBackground = Color(0xFFE1E2E8),
            surface = Color(0xFF111418),
            onSurface = Color(0xFFE1E2E8),
            surfaceVariant = Color(0xFF43474E),
            onSurfaceVariant = Color(0xFFC3C7CF),
            surfaceTint = Color(0xFF9ECAFF),
            inverseSurface = Color(0xFFE1E2E8),
            inverseOnSurface = Color(0xFF2E3135),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            outline = Color(0xFF8D9199),
            outlineVariant = Color(0xFF43474E),
            surfaceBright = Color(0xFF36393E),
            surfaceDim = Color(0xFF111418),
            surfaceContainerLowest = Color(0xFF0B0E13),
            surfaceContainerLow = Color(0xFF191C20),
            surfaceContainer = Color(0xFF1D2024),
            surfaceContainerHigh = Color(0xFF272A2F),
            surfaceContainerHighest = Color(0xFF32353A),
        ),
    )

    /** Green, with teal and blue accents, on the Material baseline's neutral colors. */
    val Emerald = ColorPalette(
        light = lightColorScheme().copy(
            primary = Color(0xFF00C853),
            secondary = Color(0xFF26A69A),
            tertiary = Color(0xFF2979FF),
        ),
        dark = darkColorScheme().copy(
            primary = Color(0xFF00E676),
            onPrimary = Color(0xFF00391A),
            secondary = Color(0xFF4DB6AC),
            onSecondary = Color(0xFF003732),
            tertiary = Color(0xFF82B1FF),
            onTertiary = Color(0xFF002E69),
        ),
    )
}
