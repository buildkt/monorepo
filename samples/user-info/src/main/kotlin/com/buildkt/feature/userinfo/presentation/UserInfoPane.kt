package com.buildkt.feature.userinfo.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.components.*
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = UserInfoUiState::class,
    intent = UserInfoIntent::class
)
fun UserInfoPane(
    state: UserInfoUiState,
    onIntent: (UserInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopAppBar(title = "User Information") },
        modifier = modifier
    ) { contentPadding ->
        ContentUserInfo(
            state = state,
            onIntent = onIntent,
            modifier = Modifier
                .padding(paddingValues = contentPadding)
                .padding(horizontal = MaterialTheme.spacers.medium),
        )
    }
}

@Composable
private fun ContentUserInfo(
    state: UserInfoUiState,
    onIntent: (UserInfoIntent) -> Unit,
    modifier: Modifier = Modifier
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
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "Last Name",
            supportingText = "Ex. Doe",
            value = state.lastName,
            onValueChange = { onIntent(UserInfoIntent.LastNameChanged(value = it)) },
            errorText = state.lastNameError,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { onIntent(UserInfoIntent.SaveUserInfo) },
            enabled = state.isSaveEnabled,
            isLoading = state.isLoading,
            text = "Save"
        )
    }
}

@Composable
@PreviewLightDark
private fun PreviewUserInfoPane() = ExtendedMaterialTheme {
    UserInfoPane(
        state = UserInfoUiState(),
        onIntent = { },
    )
}