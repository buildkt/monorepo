package com.buildkt.app.ui.pane.scheme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildkt.app.R
import com.buildkt.app.ui.component.ColorBox
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorSchemeSelector(
    state: ColorSchemeSelectorUIState,
    onBack: () -> Unit,
    onFirstColorUpdated: (color: Color) -> Unit,
    onSecondColorUpdated: (color: Color) -> Unit,
    onThirdColorUpdated: (color: Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.colors),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            windowInsets = WindowInsets(0.dp),
        )

        ColorRow(
            text = state.firstColor.name,
            color = state.firstColor.color,
            onClick = { onFirstColorUpdated(state.firstColor.color) },
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium)
        )

        ColorRow(
            text = state.secondColor.name,
            color = state.secondColor.color,
            onClick = { onSecondColorUpdated(state.secondColor.color) },
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium)
        )

        ColorRow(
            text = state.thirdColor.name,
            color = state.thirdColor.color,
            onClick = { onThirdColorUpdated(state.thirdColor.color) },
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .padding(bottom = MaterialTheme.spacers.small)
        )
    }
}

@Composable
private fun ColorRow(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = MaterialTheme.spacers.large)
            .clickable(onClick = onClick)
    ) {
        ColorBox(color = color)

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview
@Composable
fun ColorSchemeSelectorPreview() {
    ExtendedMaterialTheme {
        ColorSchemeSelector(
            state = ColorSchemeSelectorUIState(
                appId = "test",
                firstColor = ColorUiState(
                    color = MaterialTheme.colorScheme.primary,
                    name = "Primary",
                ),
                secondColor = ColorUiState(
                    color = MaterialTheme.colorScheme.secondary,
                    name = "Secondary",
                ),
                thirdColor = ColorUiState(
                    color = MaterialTheme.colorScheme.tertiary,
                    name = "Tertiary",
                ),
            ),
            onFirstColorUpdated = { },
            onSecondColorUpdated = { },
            onThirdColorUpdated = { },
            onBack = { },
        )
    }
}
