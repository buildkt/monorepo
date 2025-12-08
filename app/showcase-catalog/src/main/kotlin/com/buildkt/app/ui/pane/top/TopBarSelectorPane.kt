package com.buildkt.app.ui.pane.top

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.buildkt.material3.components.TopAppBar
import com.buildkt.material3.components.TopAppBarPrimary
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarSelectorPane(
    state: TopBarSelectorUiState,
    onTopBarSelected: (TopAppBar) -> Unit,
    onSave: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) { onSaved() }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
            navigationIcon = {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                }
            },
            title = {
                Text(
                    text = "Top Bar",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            windowInsets = WindowInsets(0.dp),
        )

        OutlinedCard(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Column(
                modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = state.isDefaultTopBarSelected,
                        onClick = { onTopBarSelected(TopAppBar.Default)}
                    )
                    Text(
                        text = "Default",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                TopAppBar(title = "Top Bar")
            }
        }

        OutlinedCard(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Column(
                modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = state.isPrimaryTopBarSelected,
                        onClick = { onTopBarSelected(TopAppBar.Primary)}
                    )
                    Text(
                        text = "Primary color",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                TopAppBarPrimary(title = "Top Bar")
            }
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = MaterialTheme.spacers.medium)
        ) {
            Text("Confirm")
        }
    }
}

@PreviewLightDark
@Composable
fun TopBarSelectorPanePreview() {
    ExtendedMaterialTheme {
        TopBarSelectorPane(
            state = TopBarSelectorUiState(
                appId = "",
                isDefaultTopBarSelected = false,
                isPrimaryTopBarSelected = true,
            ),
            onTopBarSelected = { },
            onSave = { },
            onSaved = { },
        )
    }
}
