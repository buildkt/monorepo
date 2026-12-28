package com.buildkt.pricetrack.desktop.window

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties

/**
 * Keeps the window's bounds in [file] between runs. Losing them only means the window opens at its default size, so a
 * file that is missing, damaged or can't be written is never an error.
 */
internal class WindowBoundsStore(private val file: Path) {

    fun load(): WindowBounds? {
        val properties = Properties()
        try {
            Files.newInputStream(file).use(properties::load)
        } catch (_: IOException) {
            return null
        } catch (_: IllegalArgumentException) {
            // A malformed Unicode escape
            return null
        }

        fun int(key: String): Int? = properties.getProperty(key)?.toIntOrNull()
        return WindowBounds(
            x = int(X) ?: return null,
            y = int(Y) ?: return null,
            width = int(WIDTH)?.takeIf { it > 0 } ?: return null,
            height = int(HEIGHT)?.takeIf { it > 0 } ?: return null,
            isMaximized = properties.getProperty(MAXIMIZED).toBoolean(),
        )
    }

    fun save(bounds: WindowBounds) {
        val properties = Properties().apply {
            setProperty(X, bounds.x.toString())
            setProperty(Y, bounds.y.toString())
            setProperty(WIDTH, bounds.width.toString())
            setProperty(HEIGHT, bounds.height.toString())
            setProperty(MAXIMIZED, bounds.isMaximized.toString())
        }
        try {
            Files.createDirectories(file.parent)
            Files.newOutputStream(file).use { properties.store(it, null) }
        } catch (_: IOException) {
            // The next change tries again
        }
    }

    private companion object {
        const val X = "x"
        const val Y = "y"
        const val WIDTH = "width"
        const val HEIGHT = "height"
        const val MAXIMIZED = "maximized"
    }
}
