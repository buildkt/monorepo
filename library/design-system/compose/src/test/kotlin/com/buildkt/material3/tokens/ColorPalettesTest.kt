package com.buildkt.material3.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Test

/** The contrast WCAG AA asks of text. */
private const val MIN_TEXT_CONTRAST = 4.5f

class ColorPalettesTest {

    private val schemes = mapOf(
        "Ocean" to ColorPalettes.Ocean,
        "Forest" to ColorPalettes.Forest,
        "Sunset" to ColorPalettes.Sunset,
        "Lavender" to ColorPalettes.Lavender,
    ).flatMap { (name, palette) -> listOf("$name light" to palette.light, "$name dark" to palette.dark) }

    @Test
    fun `text is readable in every palette, light and dark`() {
        val unreadable = schemes.flatMap { (scheme, colors) ->
            colors.textOnBackground()
                .mapValues { (_, pair) -> contrast(pair.first, pair.second) }
                .filterValues { it < MIN_TEXT_CONTRAST }
                .map { (roles, contrast) -> "$scheme: $roles is $contrast" }
        }

        assertEquals(emptyList<String>(), unreadable)
    }

    /** Each text color with the backgrounds the design system and the apps can draw it on. */
    private fun ColorScheme.textOnBackground(): Map<String, Pair<Color, Color>> {
        val surfaces = mapOf(
            "background" to background,
            "surface" to surface,
            "surfaceVariant" to surfaceVariant,
            "surfaceContainerLowest" to surfaceContainerLowest,
            "surfaceContainerLow" to surfaceContainerLow,
            "surfaceContainer" to surfaceContainer,
            "surfaceContainerHigh" to surfaceContainerHigh,
            "surfaceContainerHighest" to surfaceContainerHighest,
        )
        val textOnSurfaces = mapOf(
            "onSurface" to onSurface,
            "onSurfaceVariant" to onSurfaceVariant,
            "primary" to primary,
            "error" to error,
        )

        return textOnSurfaces.flatMap { (textRole, text) ->
            surfaces.map { (surfaceRole, surface) -> "$textRole on $surfaceRole" to (text to surface) }
        }.toMap() + mapOf(
            "onBackground" to (onBackground to background),
            "onPrimary" to (onPrimary to primary),
            "onPrimaryContainer" to (onPrimaryContainer to primaryContainer),
            "onSecondary" to (onSecondary to secondary),
            "onSecondaryContainer" to (onSecondaryContainer to secondaryContainer),
            "onTertiary" to (onTertiary to tertiary),
            "onTertiaryContainer" to (onTertiaryContainer to tertiaryContainer),
            "onError" to (onError to error),
            "onErrorContainer" to (onErrorContainer to errorContainer),
            // Snackbars
            "inverseOnSurface" to (inverseOnSurface to inverseSurface),
            "inversePrimary" to (inversePrimary to inverseSurface),
        )
    }

    /** WCAG's contrast ratio, from 1 to 21. */
    private fun contrast(first: Color, second: Color): Float {
        val (darker, lighter) = listOf(first.luminance(), second.luminance()).sorted()
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
