package com.buildkt.material3.tokens

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme

/** The colors of the user's wallpaper, or `null` before Android 12, which doesn't have them. */
fun ColorPalettes.wallpaper(context: Context): ColorPalette? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    ColorPalette(light = dynamicLightColorScheme(context), dark = dynamicDarkColorScheme(context))
} else {
    null
}
