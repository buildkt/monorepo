package com.fabrik.app.ui.pane.preview.flow

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fabrik.app.R
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.feature.address.AddressPane
import com.fabrik.feature.address.AddressUiState

@Composable
fun AddressPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.address_preview_title),
        shortDescription = stringResource(R.string.address_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier.fillMaxSize(),
    ) {
        ExtendedMaterialTheme(colorScheme) {
            AddressPane(
                state = AddressUiState(),
                onIntent = { },
            )
        }
    }
}