package com.buildkt.pricetrack.desktop.window

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import java.awt.Rectangle
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import org.junit.jupiter.api.io.TempDir

class SavedWindowStateTest {

    private val laptop = Rectangle(0, 0, 1920, 1080)
    private val secondScreen = Rectangle(1920, 0, 2560, 1440)
    private val bounds = WindowBounds(x = 2000, y = 100, width = 900, height = 700)

    @TempDir
    lateinit var folder: Path

    @Test
    fun `bounds survive a restart, creating the folder on first use`() {
        val file = folder.resolve("PriceTrack").resolve("window.properties")

        WindowBoundsStore(file).save(bounds.copy(isMaximized = true))

        assertEquals(bounds.copy(isMaximized = true), WindowBoundsStore(file).load())
    }

    @Test
    fun `a missing or damaged file means no saved bounds`() {
        val file = folder.resolve("window.properties")
        val store = WindowBoundsStore(file)

        assertNull(store.load())
        listOf("not properties", "x=1\ny=2\nwidth=wide\nheight=3", "x=1\ny=2\nwidth=0\nheight=3", "x=\\u00zz").forEach {
            Files.writeString(file, it)
            assertNull(store.load(), it)
        }
    }

    @Test
    fun `a file that cannot be written is ignored`() {
        val notAFolder = Files.writeString(folder.resolve("file"), "")

        WindowBoundsStore(notAFolder.resolve("window.properties")).save(bounds)
    }

    @Test
    fun `the window reopens where it was`() {
        val state = windowState(saved = bounds, screens = listOf(laptop, secondScreen))

        assertEquals(WindowPosition(2000.dp, 100.dp), state.position)
        assertEquals(DpSize(900.dp, 700.dp), state.size)
        assertEquals(WindowPlacement.Floating, state.placement)
    }

    @Test
    fun `the window is centered when its screen is gone`() {
        val state = windowState(saved = bounds, screens = listOf(laptop))

        assertFalse(state.position.isSpecified)
    }

    @Test
    fun `a window whose title bar is above the screen is not reachable`() {
        assertFalse(bounds.copy(x = 100, y = -200).isReachableOn(listOf(laptop)))
    }

    @Test
    fun `maximizing keeps the floating bounds`() {
        val maximized = WindowState(
            placement = WindowPlacement.Maximized,
            position = WindowPosition(0.dp, 0.dp),
            size = DpSize(1920.dp, 1080.dp),
        )

        assertEquals(bounds.copy(isMaximized = true), maximized.toBounds(last = bounds))
        assertNull(maximized.toBounds(last = null))
    }
}
