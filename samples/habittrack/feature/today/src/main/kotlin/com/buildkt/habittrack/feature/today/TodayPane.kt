package com.buildkt.habittrack.feature.today

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = TodayUiState::class,
    intent = TodayIntent::class,
    requiresInitialState = true,
)
@Composable
@Suppress("UNUSED_PARAMETER") // The generated navigation code passes both; the empty screen needs neither
fun TodayPane(
    state: TodayUiState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.habittrack_today_screen_title),
    ) {
        EmptyState(
            title = stringResource(id = R.string.habittrack_today_empty_state_title),
            description = stringResource(id = R.string.habittrack_today_empty_state_description),
            icon = Icons.Outlined.TaskAlt,
        )
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Empty() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TodayPane(state = TodayUiState, onIntent = {})
    }
}
