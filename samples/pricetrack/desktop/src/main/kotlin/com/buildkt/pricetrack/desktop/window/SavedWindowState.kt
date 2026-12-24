package com.buildkt.pricetrack.desktop.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.runningFold

private val DefaultSize = DpSize(width = 1100.dp, height = 760.dp)

/** A resize or drag changes the bounds on every frame; wait until it settles. */
private val SaveDelay = 300.milliseconds

/**
 * A [WindowState] that starts with the bounds in [store] and saves every change to it. Saving as the window changes,
 * and not when it closes, also covers quitting from the macOS menu or a shutdown.
 */
@OptIn(FlowPreview::class)
@Composable
internal fun rememberSavedWindowState(store: WindowBoundsStore): WindowState {
    val saved = remember(store) { store.load() }
    val state = remember(store) { windowState(saved = saved, screens = currentScreens()) }

    LaunchedEffect(store, state) {
        snapshotFlow { Triple(state.placement, state.position, state.size) }
            .runningFold(saved) { last, _ -> state.toBounds(last) }
            .mapNotNull { it }
            .debounce(SaveDelay)
            // A few bytes, so it's fine on the UI thread
            .collect(store::save)
    }
    return state
}

/** The [saved] bounds, unless they are on a screen that is no longer connected; then the default, centered. */
internal fun windowState(saved: WindowBounds?, screens: List<Rectangle>): WindowState {
    val reachable = saved?.takeIf { it.isReachableOn(screens) }
    return WindowState(
        placement = if (saved?.isMaximized == true) WindowPlacement.Maximized else WindowPlacement.Floating,
        position = reachable?.let { WindowPosition(it.x.dp, it.y.dp) } ?: WindowPosition(Alignment.Center),
        size = reachable?.let { DpSize(it.width.dp, it.height.dp) } ?: DefaultSize,
    )
}

/**
 * The bounds to save. A maximized window reports the screen's size, so its floating bounds are those from [last];
 * `null` while there are none to keep.
 */
internal fun WindowState.toBounds(last: WindowBounds?): WindowBounds? {
    val position = position
    return when {
        placement != WindowPlacement.Floating -> last?.copy(isMaximized = placement == WindowPlacement.Maximized)
        !position.isSpecified -> last
        else -> WindowBounds(
            x = position.x.value.roundToInt(),
            y = position.y.value.roundToInt(),
            width = size.width.value.roundToInt(),
            height = size.height.value.roundToInt(),
        )
    }
}

private fun currentScreens(): List<Rectangle> =
    GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map { it.defaultConfiguration.bounds }
