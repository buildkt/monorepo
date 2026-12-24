package com.buildkt.pricetrack.desktop

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.pricetrack.desktop.resources.Res
import com.buildkt.pricetrack.desktop.resources.pricetrack_desktop_app_name
import com.buildkt.pricetrack.desktop.resources.pricetrack_desktop_empty_description
import com.buildkt.pricetrack.desktop.resources.pricetrack_desktop_empty_title
import org.jetbrains.compose.resources.stringResource

/** The window's content: the app's theme around a placeholder, until the first shared screen replaces it. */
@Composable
internal fun PriceTrackDesktopApp(darkTheme: Boolean = isSystemInDarkTheme()) {
    ExtendedMaterialTheme(palette = ColorPalettes.Emerald, darkTheme = darkTheme) {
        ScreenScaffold(title = stringResource(Res.string.pricetrack_desktop_app_name)) {
            EmptyState(
                title = stringResource(Res.string.pricetrack_desktop_empty_title),
                description = stringResource(Res.string.pricetrack_desktop_empty_description),
            )
        }
    }
}
