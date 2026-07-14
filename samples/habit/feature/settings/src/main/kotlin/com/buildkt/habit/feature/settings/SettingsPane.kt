package com.buildkt.habit.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.habit.domain.Language
import com.buildkt.habit.domain.repository.ThemeMode
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.IconBox
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@MviScreen(
    uiState = SettingsUiState::class,
    intent = SettingsIntent::class,
)
fun SettingsPane(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(SettingsIntent.PaneLaunched) }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    if (state.isThemeBottomSheetVisible) {
        val scope = rememberCoroutineScope()
        val sheetState = rememberModalBottomSheetState()
        ThemeModeBottomSheet(
            sheetState = sheetState,
            selectedMode = state.selectedThemeMode,
            onModeSelected = { onIntent(SettingsIntent.ThemeModeSelected(mode = it)) },
            onDismiss = {
                scope.launch {
                    sheetState.hide()
                }.invokeOnCompletion { onIntent(SettingsIntent.ThemeBottomSheetDismissed) }
            },
        )
    }

    if (state.isLanguageBottomSheetVisible) {
        LanguageBottomSheet(
            selectedLanguage = state.selectedLanguage,
            onLanguageSelected = { onIntent(SettingsIntent.LanguageSelected(language = it)) },
            onDismiss = { onIntent(SettingsIntent.LanguageBottomSheetDismissed) },
        )
    }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(R.string.settings_title),
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { onIntent(SettingsIntent.HabitsTabClicked) },
                        label = stringResource(R.string.nav_habits),
                        icon = Icons.Outlined.Home,
                        selected = false
                    )
                },
                navigationBarItem2 = {
                    NavigationBarItem(
                        onClick = { onIntent(SettingsIntent.AnalyticsTabClicked) },
                        label = stringResource(R.string.nav_analytics),
                        icon = Icons.Outlined.Analytics,
                        selected = false
                    )
                },
                navigationBarItem3 = {
                    NavigationBarItem(
                        onClick = { },
                        label = stringResource(R.string.nav_settings),
                        icon = Icons.Outlined.Settings,
                        selected = true
                    )
                }
            )
        },
        content = {
            Column(
                verticalArrangement = Arrangement
                    .spacedBy(space = MaterialTheme.spacers.small),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                SectionHeader(stringResource(R.string.settings_section_general))
                SettingsListItem(
                    icon = Icons.Outlined.Palette,
                    title = stringResource(R.string.settings_theme),
                    subtitle = state.selectedThemeMode.toDisplayLabel(),
                    onClick = { onIntent(SettingsIntent.ThemeItemClicked) },
                )
                SettingsListItem(
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.settings_language),
                    subtitle = state.selectedLanguage.toDisplayLabel(),
                    onClick = { onIntent(SettingsIntent.LanguageItemClicked) },
                )

                SectionHeader(stringResource(R.string.settings_section_habits))
                SettingsListItem(
                    icon = Icons.Outlined.Archive,
                    title = stringResource(R.string.settings_archived_habits),
                    comingSoon = true,
                    onClick = { onIntent(SettingsIntent.ArchivedHabitItemClicked) },
                )

                SectionHeader(stringResource(R.string.settings_section_data))
                SettingsListItem(
                    icon = Icons.Outlined.SyncAlt,
                    title = stringResource(R.string.settings_export_data),
                    comingSoon = true,
                    onClick = { onIntent(SettingsIntent.ExportDataTabClicked) },
                )
            }
        },
    )
}

@Composable
private fun SettingsListItem(
    onClick: () -> Unit,
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    comingSoon: Boolean = false,
) {
    val nullableOnClick = if (comingSoon) null else onClick

    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacers.medium),
        onClick = nullableOnClick,
        leadingContent = { IconBox(icon = icon) },
        trailingContent = {
            if (comingSoon) {
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(all = MaterialTheme.spacers.extraSmall)
                ) {
                    Text(
                        text = stringResource(R.string.coming_soon),
                        style = TextStyle.BodySubtle,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                )
            }
        },
        content = {
            Text(
                text = title,
                style = TextStyle.Body,
                color = MaterialTheme.colorScheme.onSurface,
            )
            subtitle?.let {
                Text(
                    text = subtitle,
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = TextStyle.Title,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacers.medium, bottom = MaterialTheme.spacers.extraSmall)
            .padding(horizontal = MaterialTheme.spacers.medium),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeBottomSheet(
    sheetState: SheetState,
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacers.large)
                .padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Text(
                text = stringResource(R.string.settings_select_theme),
                style = TextStyle.Title,
            )

            ThemeModeListItem(
                icon = Icons.Outlined.LightMode,
                label = stringResource(R.string.settings_theme_light),
                isSelected = selectedMode == ThemeMode.Light,
                onClick = { onModeSelected(ThemeMode.Light) },
            )

            ThemeModeListItem(
                icon = Icons.Outlined.DarkMode,
                label = stringResource(R.string.settings_theme_dark),
                isSelected = selectedMode == ThemeMode.Dark,
                onClick = { onModeSelected(ThemeMode.Dark) },
            )

            ThemeModeListItem(
                icon = Icons.Outlined.BrightnessAuto,
                label = stringResource(R.string.settings_theme_auto),
                isSelected = selectedMode == ThemeMode.Auto,
                onClick = { onModeSelected(ThemeMode.Auto) },
            )
        }
    }
}

@Composable
private fun ThemeModeListItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        leadingContent = { IconBox(icon = icon) },
        content = { Text(text = label, style = TextStyle.Body) },
        trailingContent = { RadioButton(selected = isSelected, onClick = null) }
    )
}

@Composable
private fun ThemeMode.toDisplayLabel(): String = when (this) {
    ThemeMode.Light -> stringResource(R.string.settings_theme_light)
    ThemeMode.Dark -> stringResource(R.string.settings_theme_dark)
    ThemeMode.Auto -> stringResource(R.string.settings_theme_auto)
}

@Composable
private fun Language.toDisplayLabel(): String = when (this) {
    Language.DeviceDefault -> stringResource(R.string.settings_language_device_default)
    Language.English -> stringResource(R.string.settings_language_english)
    Language.Spanish -> stringResource(R.string.settings_language_spanish)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageBottomSheet(
    selectedLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacers.large)
                .padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Text(
                text = stringResource(R.string.settings_select_language),
                style = TextStyle.Title,
            )

            Language.entries.forEach { language ->
                LanguageListItem(
                    language = language,
                    isSelected = selectedLanguage == language,
                    onClick = { onLanguageSelected(language) },
                )
            }
        }
    }
}

@Composable
private fun LanguageListItem(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        leadingContent = { IconBox(icon = Icons.Outlined.Language) },
        content = { Text(text = language.toDisplayLabel(), style = TextStyle.Body) },
        trailingContent = { RadioButton(selected = isSelected, onClick = onClick) }
    )
}

@Preview(name = "Settings")
@Composable
private fun SettingsPanePreview() {
    ExtendedMaterialTheme {
        SettingsPane(
            state = SettingsUiState(),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
