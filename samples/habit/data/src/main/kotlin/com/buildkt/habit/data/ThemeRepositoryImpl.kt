package com.buildkt.habit.data

import android.content.Context
import android.content.SharedPreferences
import com.buildkt.habit.domain.repository.ThemeMode
import com.buildkt.habit.domain.repository.ThemeRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class ThemeRepositoryImpl(context: Context) : ThemeRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override val themeMode: Flow<ThemeMode> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_THEME_MODE) {
                trySend(getCurrentThemeMode())
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(getCurrentThemeMode())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    private fun getCurrentThemeMode(): ThemeMode {
        val name = prefs.getString(KEY_THEME_MODE, ThemeMode.Auto.name)
        return ThemeMode.entries.find { it.name == name } ?: ThemeMode.Auto
    }

    companion object {
        private const val PREFS_NAME = "habit_theme_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
