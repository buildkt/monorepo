package com.buildkt.habittrack.domain

/** The user's choices. The defaults are what a fresh install starts with. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: ThemePalette = ThemePalette.OCEAN,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ThemePalette {
    OCEAN,
    FOREST,
    SUNSET,
    LAVENDER,

    /** The colors of the user's wallpaper. Android 12 and later only. */
    WALLPAPER,
}
