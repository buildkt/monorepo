package com.buildkt.habittrack.composition.presentation.theme

import android.app.UiModeManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.ColorPalette
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.wallpaper

// Behind the navigation buttons on Android 8 to 9, as enableEdgeToEdge has them by default
private val LightScrim = Color.argb(0xe6, 0xff, 0xff, 0xff)
private val DarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

/** The colors and the mode the user chose in Settings, also for the system bars' icons. */
@Composable
internal fun HabitTrackTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBarsEffect(darkTheme = darkTheme)
    LaunchScreenEffect(mode = settings.themeMode)

    val context = LocalContext.current
    val palette = remember(context, settings.themePalette) { settings.themePalette.colorPalette(context) }
    ExtendedMaterialTheme(palette = palette, darkTheme = darkTheme, content = content)
}

/** The system bars follow the phone's mode unless they're told otherwise, and dark icons don't show on dark colors. */
@Composable
private fun SystemBarsEffect(darkTheme: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity

    DisposableEffect(activity, darkTheme) {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { darkTheme },
        )
        onDispose {}
    }
}

/**
 * Tells Android the chosen mode, which it remembers for the launch screen and the empty window it shows before the app
 * has read its settings. Before Android 12 those can only follow the phone's mode.
 */
@Composable
private fun LaunchScreenEffect(mode: ThemeMode) {
    val context = LocalContext.current

    LaunchedEffect(context, mode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
                when (mode) {
                    ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            )
        }
    }
}

private fun ThemePalette.colorPalette(context: Context): ColorPalette = when (this) {
    ThemePalette.OCEAN -> ColorPalettes.Ocean
    ThemePalette.FOREST -> ColorPalettes.Forest
    ThemePalette.SUNSET -> ColorPalettes.Sunset
    ThemePalette.LAVENDER -> ColorPalettes.Lavender
    ThemePalette.WALLPAPER -> ColorPalettes.wallpaper(context) ?: ColorPalettes.Ocean
}
