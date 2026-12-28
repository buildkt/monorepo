package com.buildkt.pricetrack.desktop

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import coil3.SingletonImageLoader
import com.buildkt.material3.components.CoilImageLoader
import com.buildkt.pricetrack.desktop.resources.Res
import com.buildkt.pricetrack.desktop.resources.app_icon
import com.buildkt.pricetrack.desktop.resources.pricetrack_desktop_app_name
import com.buildkt.pricetrack.desktop.window.WindowBoundsStore
import com.buildkt.pricetrack.desktop.window.rememberSavedWindowState
import java.awt.Dimension
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** PriceTrack on desktop. Run it with `./gradlew :samples:pricetrack:desktop:run`. */
fun main() {
    SingletonImageLoader.setSafe(CoilImageLoader)
    val windowBoundsStore = WindowBoundsStore(file = appDataDirectory().resolve("window.properties"))

    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberSavedWindowState(windowBoundsStore),
            title = stringResource(Res.string.pricetrack_desktop_app_name),
            icon = painterResource(Res.drawable.app_icon),
        ) {
            SideEffect { window.minimumSize = Dimension(MIN_WIDTH, MIN_HEIGHT) }
            PriceTrackDesktopApp()
        }
    }
}

/** About the size of a small phone: the narrowest layout the screens are designed for. */
private const val MIN_WIDTH = 360
private const val MIN_HEIGHT = 480
