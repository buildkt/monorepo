package com.buildkt.app.ui.pane.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.app.R
import com.buildkt.app.ui.component.ColorBox
import com.buildkt.material3.tokens.spacers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPane(
    state: SettingsUIState,
    onColors: () -> Unit,
    onTopbar: () -> Unit,
    onTypography: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .padding(bottom = MaterialTheme.spacers.small)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacers.medium)
                .clickable(onClick = onTypography)
        ) {
            SettingRow(
                title = stringResource(R.string.typographies),
                description = stringResource(R.string.select_the_typography),
                modifier = Modifier.weight(weight = 0.8f)
            )

            Box(
                modifier = Modifier
                    .background(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer
                    )
                    .padding(all = MaterialTheme.spacers.extraSmall),
            ) {
                Text(
                    text = stringResource(R.string.coming_soon),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacers.medium)
                .padding(vertical = MaterialTheme.spacers.small)
                .clickable(onClick = onColors)
        ) {
            SettingRow(
                title = stringResource(R.string.colors),
                description = stringResource(R.string.select_the_color_scheme),
                modifier = Modifier.weight(weight = 0.8f)
            )

            ColorBox(color = state.firstColor)
            ColorBox(color = state.secondColor)
            ColorBox(color = state.thirdColor)
        }

        Text(
            text = stringResource(R.string.components),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .padding(top = MaterialTheme.spacers.medium)
                .padding(bottom = MaterialTheme.spacers.small)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacers.medium)
                .padding(bottom = MaterialTheme.spacers.medium)
                .clickable(onClick = onTopbar)
        ) {
            SettingRow(
                title = stringResource(R.string.top_bar),
                description = stringResource(R.string.select_how_the_bar_looks),
                modifier = Modifier.weight(weight = 0.8f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
fun SettingsPanePreview() {
    SettingsPane(
        state = SettingsUIState(
            appId = "",
            firstColor = Color.Gray,
            secondColor = Color.Blue,
            thirdColor = Color.Gray,
        ),
        onColors = { },
        onTopbar = { },
        onTypography = { },
    )
}
