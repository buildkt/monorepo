package com.buildkt.habit.data

import android.content.Context
import android.content.SharedPreferences
import com.buildkt.habit.domain.Language
import com.buildkt.habit.domain.repository.LanguageRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class LanguageRepositoryImpl(context: Context) : LanguageRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override val language: Flow<Language> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_LANGUAGE) {
                trySend(getCurrentLanguage())
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(getCurrentLanguage())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    override suspend fun setLanguage(language: Language) {
        val valueToStore = language.code ?: DEVICE_DEFAULT_MARKER
        prefs.edit().putString(KEY_LANGUAGE, valueToStore).apply()
    }

    private fun getCurrentLanguage(): Language {
        val code = prefs.getString(KEY_LANGUAGE, DEVICE_DEFAULT_MARKER)
        if (code == DEVICE_DEFAULT_MARKER) return Language.DeviceDefault
        return Language.entries.find { it.code == code } ?: Language.DeviceDefault
    }

    companion object {
        private const val PREFS_NAME = "habit_language_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val DEVICE_DEFAULT_MARKER = "device_default"
    }
}
