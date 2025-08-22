package com.fabrik.app.ui.pane.top

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import com.fabrik.app.R
import com.fabrik.design.component.TopAppBar
import com.fabrik.design.component.TopAppBarPrimary
import com.fabrik.design.theme.spacers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarSelectorPane(
    state: TopBarSelectorUiState,
    onTopBar: (TopAppBar) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
            navigationIcon = {
                IconButton(onClick = {  }) {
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
            Column {
                Row(verticalAlignment = Alignment.CenterVertically,) {
                    Checkbox(checked = true, onCheckedChange = {})
                    Text(
                        text = "Default",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                TopAppBar(title = "Title")
            }
        }

        OutlinedCard(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically,) {
                    Checkbox(checked = false, onCheckedChange = {})
                    Text(
                        text = "Brand color",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                TopAppBarPrimary(title = "Title")
            }
        }

        Button(
            onClick = { },
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = MaterialTheme.spacers.medium)
        ) {
            Text("Confirm")
        }
    }
}

@Preview
@Composable
fun TopBarSelectorPanePreview() {
    TopBarSelectorPane(
        state = TopBarSelectorUiState(
            appId = "",
            firstColor = Color.Gray,
            secondColor = Color.Blue,
            thirdColor = Color.Gray,
        ),
        onTopBar = { },
    )
}
