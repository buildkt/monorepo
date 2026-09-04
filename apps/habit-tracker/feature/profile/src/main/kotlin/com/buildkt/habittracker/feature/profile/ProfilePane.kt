package com.buildkt.habittracker.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class,
)
@Composable
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = "Profile",
        content = {
            Text(text = "Profile Screen")
        }
    )
}
