package com.buildkt.app.data

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.set

@Singleton
class ColorSchemeRepository @Inject constructor() {

    private val appColorSchemes = mutableMapOf<String, MutableStateFlow<ColorScheme>>()

    private val defaultColorScheme: ColorScheme = lightColorScheme()

    fun updatePrimaryColor(appId: String, color: Color) = updateColor(appId) { it.copy(primary = color) }

    fun updateSurfaceColor(appId: String, color: Color) = updateColor(appId) { it.copy(surface = color) }

    fun updateOnSurfaceColor(appId: String, color: Color) = updateColor(appId) { it.copy(onSurface = color) }

    fun colorScheme(appId: String) : Flow<ColorScheme> = schemeFlow(appId)

    private fun schemeFlow(appId: String): MutableStateFlow<ColorScheme> =
        appColorSchemes.getOrPut(key = appId) { MutableStateFlow(value = defaultColorScheme) }

    private fun updateColor(appId: String, update: (ColorScheme) -> ColorScheme) {
        val flow = schemeFlow(appId)
        flow.value = update(flow.value)
    }
}
