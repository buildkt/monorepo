package com.buildkt.pricetrack.desktop

import java.nio.file.Path

private const val APP_FOLDER = "PriceTrack"

/**
 * The folder for the app's own files, where each operating system expects it: `%APPDATA%` on Windows,
 * `~/Library/Application Support` on macOS, and `$XDG_DATA_HOME` or `~/.local/share` on Linux. It may not exist yet.
 */
internal fun appDataDirectory(
    osName: String = System.getProperty("os.name"),
    userHome: String = System.getProperty("user.home"),
    environment: (String) -> String? = System::getenv,
): Path {
    fun fromEnvironment(name: String): Path? = environment(name)?.takeIf { it.isNotBlank() }?.let { Path.of(it) }

    val home = Path.of(userHome)
    val parent = when {
        osName.startsWith("Windows", ignoreCase = true) ->
            fromEnvironment("APPDATA") ?: home.resolve("AppData").resolve("Roaming")

        osName.startsWith("Mac", ignoreCase = true) -> home.resolve("Library").resolve("Application Support")
        else -> fromEnvironment("XDG_DATA_HOME") ?: home.resolve(".local").resolve("share")
    }
    return parent.resolve(APP_FOLDER)
}
