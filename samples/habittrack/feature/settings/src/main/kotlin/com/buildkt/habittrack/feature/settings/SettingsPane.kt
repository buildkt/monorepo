package com.buildkt.habittrack.feature.settings

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalette
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.material3.tokens.wallpaper
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = SettingsUiState::class,
    intent = SettingsIntent::class,
)
@Composable
fun SettingsPane(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(SettingsIntent.Load) }

    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = state.saveError?.asString()
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(message = errorMessage)
            onIntent(SettingsIntent.SaveErrorDismissed)
        }
    }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.habittrack_settings_screen_title),
        isLoading = state.settings == null,
        onBackClicked = { onIntent(SettingsIntent.NavigateBack) },
        snackbarHostState = snackbarHostState,
    ) {
        if (state.settings != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = rememberScrollState())
                    .padding(all = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.large),
            ) {
                ModeSection(
                    selected = state.settings.themeMode,
                    onSelected = { onIntent(SettingsIntent.ModeSelected(mode = it)) },
                )
                PaletteSection(
                    selected = state.settings.themePalette,
                    darkTheme = when (state.settings.themeMode) {
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                    },
                    onSelected = { onIntent(SettingsIntent.PaletteSelected(palette = it)) },
                )
            }
        }
    }
}

@Composable
private fun ModeSection(selected: ThemeMode, onSelected: (ThemeMode) -> Unit) {
    Section(title = stringResource(id = R.string.habittrack_settings_mode_section_title)) {
        ThemeMode.entries.forEach { mode ->
            OptionRow(
                text = mode.asString(),
                selected = mode == selected,
                onClick = { onSelected(mode) },
            )
        }
    }
}

@Composable
private fun PaletteSection(selected: ThemePalette, darkTheme: Boolean, onSelected: (ThemePalette) -> Unit) {
    Section(title = stringResource(id = R.string.habittrack_settings_palette_section_title)) {
        ThemePalette.entries.forEach { palette ->
            // The phone may not have wallpaper colors
            palette.colorPalette()?.let { colors ->
                OptionRow(
                    text = palette.asString(),
                    selected = palette == selected,
                    onClick = { onSelected(palette) },
                    leadingContent = { PaletteSwatch(colors = if (darkTheme) colors.dark else colors.light) },
                )
            }
        }
    }
}

/** A titled group of options, one of which is selected. */
@Composable
private fun Section(title: String, options: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)) {
        Text(text = title, modifier = Modifier.accessibilityHeading(), style = TextStyle.Title)
        Card(modifier = Modifier.selectableGroup()) { options() }
    }
}

@Composable
private fun ThemeMode.asString(): String = stringResource(
    id = when (this) {
        ThemeMode.SYSTEM -> R.string.habittrack_settings_mode_system_label
        ThemeMode.LIGHT -> R.string.habittrack_settings_mode_light_label
        ThemeMode.DARK -> R.string.habittrack_settings_mode_dark_label
    }
)

@Composable
private fun ThemePalette.asString(): String = stringResource(
    id = when (this) {
        ThemePalette.OCEAN -> R.string.habittrack_settings_palette_ocean_label
        ThemePalette.FOREST -> R.string.habittrack_settings_palette_forest_label
        ThemePalette.SUNSET -> R.string.habittrack_settings_palette_sunset_label
        ThemePalette.LAVENDER -> R.string.habittrack_settings_palette_lavender_label
        ThemePalette.WALLPAPER -> R.string.habittrack_settings_palette_wallpaper_label
    }
)

@Composable
private fun ThemePalette.colorPalette(): ColorPalette? = when (this) {
    ThemePalette.OCEAN -> ColorPalettes.Ocean
    ThemePalette.FOREST -> ColorPalettes.Forest
    ThemePalette.SUNSET -> ColorPalettes.Sunset
    ThemePalette.LAVENDER -> ColorPalettes.Lavender
    ThemePalette.WALLPAPER -> {
        val context = LocalContext.current
        remember(context) { ColorPalettes.wallpaper(context) }
    }
}

@Composable
private fun AppError.asString(): String = stringResource(
    id = if (this is AppError.Local && type == AppError.LocalType.DISK_FULL) {
        R.string.habittrack_settings_disk_full_error_message
    } else {
        R.string.habittrack_settings_unknown_error_message
    }
)

@PreviewLightDark
@Composable
private fun SettingsPanePreview_Defaults() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        SettingsPane(state = SettingsUiState(settings = AppSettings()), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun SettingsPanePreview_Chosen() {
    val darkTheme = isSystemInDarkTheme()
    ExtendedMaterialTheme(palette = ColorPalettes.Lavender, darkTheme = darkTheme) {
        SettingsPane(
            state = SettingsUiState(
                settings = AppSettings(
                    themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
                    themePalette = ThemePalette.LAVENDER,
                )
            ),
            onIntent = {},
        )
    }
}
