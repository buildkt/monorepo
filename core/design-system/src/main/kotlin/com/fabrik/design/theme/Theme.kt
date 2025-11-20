package com.fabrik.design.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

@Composable
fun BlueprintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Dynamic color is available on Android 12+
    spacers: Spacers = DefaultSpacers,
    content: @Composable () -> Unit
) {
    BlueprintTheme(
        colorScheme = when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        },
        spacers = spacers,
        content = content
    )
}


@Composable
fun BlueprintTheme(
    colorScheme: ColorScheme,
    spacers: Spacers = DefaultSpacers,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalSpacers provides spacers,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}