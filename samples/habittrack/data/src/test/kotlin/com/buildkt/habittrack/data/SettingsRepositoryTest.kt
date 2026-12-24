package com.buildkt.habittrack.data

import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import java.io.File
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class SettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()

    /** Opens the settings file, as one run of the app does, and closes it after [block]. */
    private suspend fun <T> withDataStore(block: suspend (DataStore<Preferences>) -> T): T {
        val job = Job()
        val dataStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(dispatcher + job)) {
            File(folder.root, "settings.preferences_pb")
        }
        return try {
            block(dataStore)
        } finally {
            job.cancelAndJoin()
        }
    }

    private suspend fun savedSettings() = withDataStore { SettingsRepositoryImpl(it).observe().first() }

    @Test
    fun `a fresh install has the defaults`() = runTest(dispatcher) {
        assertEquals(AppSettings(ThemeMode.SYSTEM, ThemePalette.OCEAN), savedSettings())
    }

    @Test
    fun `the choices survive a restart`() = runTest(dispatcher) {
        withDataStore {
            val repository = SettingsRepositoryImpl(it)
            repository.setThemeMode(ThemeMode.DARK)
            repository.setThemePalette(ThemePalette.FOREST)
        }

        assertEquals(AppSettings(ThemeMode.DARK, ThemePalette.FOREST), savedSettings())
    }

    @Test
    fun `an unknown value is the default, and leaves the other setting alone`() = runTest(dispatcher) {
        withDataStore {
            SettingsRepositoryImpl(it).setThemeMode(ThemeMode.LIGHT)
            it.edit { preferences -> preferences[stringPreferencesKey("theme_palette")] = "FROM_A_NEWER_VERSION" }
        }

        assertEquals(AppSettings(ThemeMode.LIGHT, ThemePalette.OCEAN), savedSettings())
    }

    @Test
    fun `wallpaper colors become the default color theme before Android 12`() = runTest(dispatcher) {
        withDataStore { SettingsRepositoryImpl(it).setThemePalette(ThemePalette.WALLPAPER) }
        assertEquals(ThemePalette.WALLPAPER, savedSettings().themePalette)

        val sdk = Build.VERSION.SDK_INT
        try {
            ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", Build.VERSION_CODES.R)
            assertEquals(ThemePalette.OCEAN, savedSettings().themePalette)
        } finally {
            ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", sdk)
        }
    }

    @Test
    fun `an unreadable file gives the defaults, but failing to save is an error`() = runTest(dispatcher) {
        val repository = SettingsRepositoryImpl(BrokenDataStore)

        assertEquals(AppSettings(), repository.observe().first())

        val error = assertFailsWith<AppErrorException> { repository.setThemeMode(ThemeMode.DARK) }.error
        assertEquals(AppError.LocalType.IO_ERROR, assertIs<AppError.Local>(error).type)
    }
}

private object BrokenDataStore : DataStore<Preferences> {

    override val data: Flow<Preferences> = flow { throw IOException("Can't read") }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        throw IOException("Can't write")
}
