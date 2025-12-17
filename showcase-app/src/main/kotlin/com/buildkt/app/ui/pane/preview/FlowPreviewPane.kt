package com.buildkt.app.ui.pane.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.app.R
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.tokens.spacers

@Composable
fun FlowPreview(
    title: String,
    description: String,
    onTheme: () -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = MaterialTheme.spacers.small),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Box(
                content = { content() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(weight = 0.8f)
                    .clip(shape = CardDefaults.shape),
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacers.medium,
                        vertical = MaterialTheme.spacers.small
                    ),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onTheme, style = ButtonStyle.Text) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        modifier = Modifier.padding(end = ButtonDefaults.IconSpacing)
                    )
                    Text(text = stringResource(R.string.theme))
                }
                Button(onClick = onLaunch, style = ButtonStyle.Primary) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(end = ButtonDefaults.IconSpacing)
                    )
                    Text(text = stringResource(R.string.launch))
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true, name = "Flow Preview")
fun FlowPreviewPreview() = ExtendedMaterialTheme {
    FlowPreview(
        title = "Address Flow",
        description = "A complete user flow for creating, viewing, and editing user addresses.",
        onTheme = {},
        onLaunch = {},
        content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text("UI Preview Goes Here", style = MaterialTheme.typography.titleMedium)
            }
        }
    )
}
