package com.buildkt.feature.featureName.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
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
    intent = FeatureNameIntent::class
)
fun CreateFeaturePane(
    state: CreateFeatureUiState,
    onIntent: (intent: FeatureNameIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Feature Name",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(FeatureNameIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(FeatureNameIntent.SaveDomain) },
                enabled = state.isFormValid,
                isLoading = false, // TODO
                text = "Save",
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(all = MaterialTheme.spacers.medium),
            )
        },
        content = {
            ContentFeatureName(
                state = state,
                onIntent = onIntent,
                modifier =
                    Modifier.padding(all = MaterialTheme.spacers.medium),
            )
        },
    )
}

@Composable
private fun ContentFeatureName(
    state: CreateFeatureUiState,
    onIntent: (FeatureNameIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(state = rememberScrollState()),
    ) {
        TextField(
            value = state.field1,
            onValueChange = { onIntent(FeatureNameIntent.Field1Changed(value = it)) },
            label = "Field 1",
            supportingText = "Enter value for field 1",
            errorText = state.field1Error,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Business, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.saveErrorMessage != null) {
            Text(
                text = state.saveErrorMessage,
                style = TextStyle.BodySubtle,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Preview(name = "Feature Name")
@Composable
private fun Preview() {
    ExtendedMaterialTheme {
        ContentFeatureName(state = CreateFeatureUiState(), onIntent = { })
    }
}
