package com.buildkt.feature.userinfo.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@Composable
@MviScreen(
    uiState = UserInfoUiState::class,
    intent = UserInfoIntent::class,
)
fun UserInfoPane(
    state: UserInfoUiState,
    onIntent: (UserInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = "User Information",
        modifier = modifier,
        isLoading = state.isLoading,
        bottomBar = {
            Button(
                onClick = { onIntent(UserInfoIntent.SaveUserInfo) },
                enabled = state.isSaveEnabled,
                isLoading = state.isLoading,
                text = "Save",
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(all = MaterialTheme.spacers.medium),
            )
        },
    ) { contentPadding ->
        ContentUserInfo(
            state = state,
            onIntent = onIntent,
            modifier = Modifier
                .padding(paddingValues = contentPadding)
                .padding(all = MaterialTheme.spacers.medium),
        )
    }
}

@Composable
private fun ContentUserInfo(
    state: UserInfoUiState,
    onIntent: (UserInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        TextField(
            label = "First Name",
            supportingText = "Ex. John Alexander",
            value = state.firstName,
            onValueChange = { onIntent(UserInfoIntent.FirstNameChanged(value = it)) },
            errorText = state.firstNameError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "Last Name",
            supportingText = "Ex. Doe",
            value = state.lastName,
            onValueChange = { onIntent(UserInfoIntent.LastNameChanged(value = it)) },
            errorText = state.lastNameError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
@PreviewLightDark
private fun PreviewUserInfoPane() =
    ExtendedMaterialTheme {
        UserInfoPane(
            state = UserInfoUiState(),
            onIntent = { },
        )
    }
