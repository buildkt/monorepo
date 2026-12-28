package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.habittrack.composition.presentation.theme.HabitTrackTheme
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.habittrack.feature.today.TodayPane
import com.buildkt.habittrack.feature.today.TodayUiState
import com.buildkt.mvi.MviScreen

/** The theme the user chose, around the [content]: in the app, the navigation graph. */
@MviScreen(
    uiState = MainUiState::class,
    intent = MainIntent::class,
    generateNavigation = false,
)
@Composable
fun MainPane(
    state: MainUiState,
    onIntent: (MainIntent) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    LaunchedEffect(Unit) { onIntent(MainIntent.ObserveSettings) }

    if (state.settings != null) {
        HabitTrackTheme(settings = state.settings) {
            // The background behind screen transitions
            Surface(
                modifier = modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                content = content,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MainPanePreview_SameAsPhone() {
    PreviewPane(settings = AppSettings())
}

/** The chosen mode wins over the phone's, which is light here. */
@Preview
@Composable
private fun MainPanePreview_Chosen() {
    PreviewPane(settings = AppSettings(themeMode = ThemeMode.DARK, themePalette = ThemePalette.SUNSET))
}

@Composable
private fun PreviewPane(settings: AppSettings) {
    MainPane(state = MainUiState(settings = settings), onIntent = {}) {
        TodayPane(state = TodayUiState(habits = emptyList()), onIntent = {})
    }
}
