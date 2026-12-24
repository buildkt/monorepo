package com.buildkt.material3.showcase.desktop

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.buildkt.material3.showcase.ShowcasePane

/** The design system's components on desktop. Run it with `./gradlew :library:design-system:showcase:desktop:run`. */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        state = rememberWindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize(width = 1100.dp, height = 760.dp),
        ),
        title = ShowcasePane.Home.title,
    ) {
        ShowcaseDesktopApp()
    }
}
