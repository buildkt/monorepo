package com.buildkt.app.ui.pane.preview.flow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarDefaults.ScreenOffset
import androidx.compose.material3.FloatingToolbarExitDirection.Companion.Bottom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Scaffold
import com.buildkt.app.R
import com.buildkt.material3.components.TopAppBarPrimary
import com.buildkt.material3.tokens.spacers

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowPreview(
    title: String,
    shortDescription: String,
    onTheme: () -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val exitAlwaysScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = Bottom)

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBarPrimary(title = title) },
    ) { innerPadding ->
        Box(
            modifier = Modifier.padding(paddingValues = innerPadding)
        ) {
            Column(
                modifier = modifier
                    .background(color = MaterialTheme.colorScheme.primary)
                    .padding(horizontal = MaterialTheme.spacers.medium)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
            ) {
                Text(
                    text = shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                OutlinedCard {
                    content()
                }
            }

            HorizontalFloatingToolbar(
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = -ScreenOffset),
                expanded = true,
                leadingContent = {
                    TextButton(onClick = onTheme) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                            )
                            Text(text = stringResource(R.string.theme))
                        }
                    }
                },
                content = {
                    TextButton(onClick = onLaunch) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                            )
                            Text(text = stringResource(R.string.launch))
                        }
                    }
                },
                scrollBehavior = exitAlwaysScrollBehavior,
            )
        }
    }
}