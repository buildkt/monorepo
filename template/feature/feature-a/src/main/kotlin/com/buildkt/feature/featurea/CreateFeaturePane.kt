package com.buildkt.feature.featurea

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@Composable
@MviScreen(
    uiState = CreateFeatureUiState::class,
    intent = CreateFeatureIntent::class,
)
fun CreateFeaturePane(
    state: CreateFeatureUiState,
    onIntent: (CreateFeatureIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Create Feature",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(CreateFeatureIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(CreateFeatureIntent.SaveDomain) },
                enabled = state.canSubmit,
                isLoading = state.isSaving,
                text = "Save",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium),
            )
        },
    ) {
        CreateFeatureContent(
            state = state,
            onIntent = onIntent,
            modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
        )
    }
}

@Composable
private fun CreateFeatureContent(
    state: CreateFeatureUiState,
    onIntent: (CreateFeatureIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        TextField(
            value = state.field1,
            onValueChange = { onIntent(CreateFeatureIntent.Field1Changed(it)) },
            label = "Field 1",
            supportingText = "Enter value for field 1",
            errorText = state.field1Error,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Title,
                    contentDescription = null,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.error != null) {
            Text(
                text = state.error,
                style = TextStyle.BodySubtle,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Preview(name = "Create Feature - Empty")
@Composable
private fun PreviewEmpty() {
    ExtendedMaterialTheme {
        CreateFeatureContent(
            state = CreateFeatureUiState(),
            onIntent = {},
        )
    }
}

@Preview(name = "Create Feature - With Error")
@Composable
private fun PreviewWithError() {
    ExtendedMaterialTheme {
        CreateFeatureContent(
            state = CreateFeatureUiState(
                field1 = "ab",
                field1Error = "Must be at least 3 characters",
            ),
            onIntent = {},
        )
    }
}

@Preview(name = "Create Feature - Valid")
@Composable
private fun PreviewValid() {
    ExtendedMaterialTheme {
        CreateFeatureContent(
            state = CreateFeatureUiState(
                field1 = "Valid input",
            ),
            onIntent = {},
        )
    }
}
