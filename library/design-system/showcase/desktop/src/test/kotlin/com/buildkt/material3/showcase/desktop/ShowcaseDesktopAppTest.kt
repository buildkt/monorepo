package com.buildkt.material3.showcase.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.showcase.ShowcaseContent
import com.buildkt.material3.showcase.ShowcasePane
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class ShowcaseDesktopAppTest {

    private val panes = ShowcasePane.entries - ShowcasePane.Home

    @Test
    fun `the sidebar opens every pane`() = runShowcase {
        val screenshots = panes.map { pane ->
            onNode(isSelectable() and hasText(pane.title)).performClick()
            val image = screenshot(name = pane.name)
            onNode(isSelectable() and hasText(pane.title)).assertIsSelected()
            image.contentPixels()
        }

        assertEquals(panes.size, screenshots.distinct().size, "Every pane shows something else")
    }

    @Test
    fun `the toggle switches between light and dark`() = runShowcase {
        val light = screenshot(name = "light")
        onNode(isToggleable()).assertIsOff().performClick()
        val dark = screenshot(name = "dark")

        onNode(isToggleable()).assertIsOn()
        assertNotEquals(light.cornerPixel(), dark.cornerPixel())
    }

    /** The phone app's navigation, which has the same content without the sidebar. */
    @Test
    fun `the home list opens every pane and its back button returns`() = runDesktopComposeUiTest {
        mainClock.autoAdvance = false
        var pane by mutableStateOf(ShowcasePane.Home)
        setContent { ExtendedMaterialTheme { ShowcaseContent(pane = pane, onNavigate = { pane = it }) } }

        panes.forEach {
            onNodeWithText(it.title).performClick()
            assertEquals(it, pane)
            mainClock.advanceTimeBy(milliseconds = 1_000)

            onNodeWithContentDescription("Back").performClick()
            assertEquals(ShowcasePane.Home, pane)
            mainClock.advanceTimeBy(milliseconds = 1_000)
        }
    }

    private fun runShowcase(block: ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = WIDTH, height = 760) {
        // The loading indicators never stop, so waiting until the UI is idle would never end
        mainClock.autoAdvance = false
        setContent { ShowcaseDesktopApp(initialDarkTheme = false) }
        block()
    }

    /** Also kept as a file for looking at; nothing compares them. */
    private fun ComposeUiTest.screenshot(name: String): BufferedImage {
        mainClock.advanceTimeBy(milliseconds = 1_000)
        val image = onRoot().captureToImage().toAwtImage()
        ImageIO.write(image, "png", File("build/desktop-screenshots").apply { mkdirs() }.resolve("$name.png"))
        return image
    }

    /** Without the sidebar, whose selection differs anyway. */
    private fun BufferedImage.contentPixels(): List<Int> {
        val contentWidth = width - SIDEBAR_WIDTH
        return getRGB(SIDEBAR_WIDTH, 0, contentWidth, height, null, 0, contentWidth).toList()
    }

    private fun BufferedImage.cornerPixel() = getRGB(width - 5, height - 5)

    private companion object {
        const val WIDTH = 1100
        const val SIDEBAR_WIDTH = 280
    }
}
