package com.buildkt.material3.tokens

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ColorPalettesTest {

    @Test
    fun `Emerald light is the Material baseline with its own accents`() {
        val baseline = lightColorScheme().copy(
            primary = Color(0xFF00C853),
            secondary = Color(0xFF26A69A),
            tertiary = Color(0xFF2979FF),
        )

        // ColorScheme has no equals; its toString lists every color
        assertEquals(baseline.toString(), ColorPalettes.Emerald.light.toString())
    }

    @Test
    fun `text on dark accents is readable`() {
        listOf(ColorPalettes.Ocean.dark, ColorPalettes.Emerald.dark).forEach { scheme ->
            assertReadable(text = scheme.onPrimary, background = scheme.primary)
            assertReadable(text = scheme.onSecondary, background = scheme.secondary)
            assertReadable(text = scheme.onTertiary, background = scheme.tertiary)
        }
    }

    /** WCAG AA: a contrast of at least 4.5 to 1. */
    private fun assertReadable(text: Color, background: Color) {
        val (darker, lighter) = listOf(text.luminance(), background.luminance()).sorted()
        val contrast = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue(contrast >= 4.5f, "Contrast of $text on $background is $contrast")
    }
}
