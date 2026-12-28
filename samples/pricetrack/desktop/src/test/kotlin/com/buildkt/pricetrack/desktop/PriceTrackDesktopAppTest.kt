package com.buildkt.pricetrack.desktop

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import com.buildkt.material3.tokens.ColorPalettes
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

class PriceTrackDesktopAppTest {

    @Test
    fun `the window's content renders in the app's colors`() {
        val schemes = mapOf(false to ColorPalettes.Emerald.light, true to ColorPalettes.Emerald.dark)
        schemes.forEach { (darkTheme, colors) ->
            val image = render(darkTheme)
            save(image, name = if (darkTheme) "app-dark.png" else "app-light.png")

            val pixels = Bitmap.makeFromImage(image)
            assertEquals(colors.background.toArgb(), pixels.getColor(5, pixels.height - 5))
            // The title, icon and text
            val middleRow = (0 until pixels.width).map { x -> pixels.getColor(x, pixels.height / 2) }
            assertTrue(middleRow.any { it != colors.background.toArgb() })
        }
    }

    private fun render(darkTheme: Boolean): Image {
        val scene = ImageComposeScene(width = 1100, height = 760, density = Density(1f)) {
            PriceTrackDesktopApp(darkTheme = darkTheme)
        }
        return try {
            scene.render()
        } finally {
            scene.close()
        }
    }

    /** Kept for looking at; nothing compares them. */
    private fun save(image: Image, name: String) {
        val png = assertNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes
        File("build/desktop-screenshots").apply { mkdirs() }.resolve(name).writeBytes(png)
    }
}
