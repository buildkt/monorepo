package com.fabrik.material3.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * A consumer layout that adapts its presentation based on the ambient [ScreenDisplay]
 * provided by a [PaneAmbientProvider]. This is what a feature pane should use.
 *
 * @param scaffoldContent The UI to show when the ambient display is [ScreenDisplay.Scaffold].
 * @param modalContent The UI to show when the ambient display is [ScreenDisplay.Modal].
 */
@Composable
fun AdaptivePane(
    scaffoldContent: @Composable () -> Unit,
    modalContent: @Composable () -> Unit,
) {
    when (PaneAmbient.display) {
        ScreenDisplay.Scaffold -> scaffoldContent()
        ScreenDisplay.Modal -> modalContent()
    }
}

/**
 * A layout that provides an ambient [ScreenDisplay] and [TopAppBar] configuration.
 * The host uses this to define how descendant panes should be displayed.
 *
 * @param display The way content should be displayed (Scaffold or Modal).
 * @param topAppBar The configuration for the TopAppBar.
 * @param content The composable content that will inherit this configuration.
 */
@Composable
fun PaneAmbientProvider(
    display: ScreenDisplay,
    topAppBar: TopAppBar,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTopAppBar provides topAppBar,
        LocalScreenDisplay provides display,
    ) { content() }
}

object PaneAmbient {

    val display: ScreenDisplay
        @Composable get() = LocalScreenDisplay.current

    val topAppBar: TopAppBar
        @Composable get() = LocalTopAppBar.current

}

enum class ScreenDisplay { Scaffold, Modal }

private val LocalScreenDisplay = staticCompositionLocalOf { ScreenDisplay.Scaffold }