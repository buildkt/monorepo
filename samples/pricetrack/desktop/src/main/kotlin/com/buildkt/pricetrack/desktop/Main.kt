package com.buildkt.pricetrack.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.buildkt.material3.ExtendedMaterialTheme

/**
 * PriceTrack on desktop (spike): the shared supermarket list, backed by an in-memory repository.
 *
 * Run it with `./gradlew :samples:pricetrack:desktop:run`.
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "PriceTrack",
        state = rememberWindowState(width = 480.dp, height = 800.dp),
    ) {
        ExtendedMaterialTheme {
            SupermarketListScreen(
                repository = InMemorySupermarketRepository(),
                onNavigateBack = ::exitApplication,
            )
        }
    }
}
