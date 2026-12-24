package com.buildkt.habittrack.feature.settings

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.queued
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@MviSideEffects(uiState = SettingsUiState::class)
class SettingsSideEffects @Inject constructor(private val repository: SettingsRepository) : SettingsSideEffectMap() {

    override val load get() = load(repository).latest()

    // One at a time, so the last choice tapped is the one that stays
    override val modeSelected get() = saveMode(repository).queued()

    override val paletteSelected get() = savePalette(repository).queued()
}

private fun load(repository: SettingsRepository) = observableSideEffect<SettingsUiState, SettingsIntent> {
    repository.observe().map { SettingsIntent.SettingsLoaded(settings = it) }
}

private fun saveMode(repository: SettingsRepository) =
    sideEffect<SettingsUiState, SettingsIntent.ModeSelected, SettingsIntent> { _, intent ->
        save { repository.setThemeMode(intent.mode) }
    }

private fun savePalette(repository: SettingsRepository) =
    sideEffect<SettingsUiState, SettingsIntent.PaletteSelected, SettingsIntent> { _, intent ->
        save { repository.setThemePalette(intent.palette) }
    }

/** Runs [block]; the saved choice then arrives through [SettingsRepository.observe]. */
private suspend fun save(block: suspend () -> Unit): SettingsIntent? = runCatchingCancellable { block() }.fold(
    onSuccess = { null },
    onFailure = { SettingsIntent.SaveFailed(it.toAppError()) },
)

private fun Throwable.toAppError(): AppError = (this as? AppErrorException)?.error ?: AppError.Unknown(this)
