package com.buildkt.pricetrack.desktop.window

import java.awt.Rectangle

/**
 * Where the window was when it wasn't maximized, and whether it was maximized. Keeping both means that un-maximizing
 * after a restart goes back to the previous size.
 *
 * The unit is dp, which on desktop equals the coordinates AWT uses for windows and screens.
 */
internal data class WindowBounds(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val isMaximized: Boolean = false,
) {
    /** Whether enough of the title bar is on one of [screens] to see the window and drag it. */
    fun isReachableOn(screens: List<Rectangle>): Boolean {
        val titleBar = Rectangle(x, y, width, TITLE_BAR_HEIGHT)
        return screens.any { screen ->
            val visible = screen.intersection(titleBar)
            visible.width >= MIN_VISIBLE_WIDTH && visible.height >= TITLE_BAR_HEIGHT / 2
        }
    }

    private companion object {
        const val TITLE_BAR_HEIGHT = 32
        const val MIN_VISIBLE_WIDTH = 100
    }
}
