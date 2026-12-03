package com.buildkt.material3.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.IconBox
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ListItemPlaceholder
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers

@Composable
fun DesignSystemShowcasePane(
    modifier: Modifier = Modifier,
) {
    var textValue by remember { mutableStateOf("BuildKT Design System") }

    ScreenScaffold(
        title = "Design System Showcase",
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacers.medium)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.large)
        ) {
            // Typography Section
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(text = "Typography", style = TextStyle.Title)
                Text(text = "Display Headline", style = TextStyle.Display)
                Text(text = "Headline Style", style = TextStyle.Headline)
                Text(text = "Title Style", style = TextStyle.Title)
                Text(text = "Body Style - Expressive Material 3 Design Tokens", style = TextStyle.Body)
                Text(text = "Subtle Body Style", style = TextStyle.BodySubtle)
            }

            // Buttons Section
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(text = "Buttons", style = TextStyle.Title)
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                    Button(
                        text = "Primary",
                        onClick = {},
                        style = ButtonStyle.Primary
                    )
                    Button(
                        text = "Outlined",
                        onClick = {},
                        style = ButtonStyle.Outlined
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                    Button(
                        text = "With Icon",
                        onClick = {},
                        leadingIcon = Icons.Default.Add
                    )
                    Button(
                        text = "Loading",
                        onClick = {},
                        isLoading = true
                    )
                }
            }

            // Text Fields Section
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(text = "Text Fields", style = TextStyle.Title)
                TextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    label = "Expressive Text Field",
                    supportingText = "Supports Material 3 styling and errors"
                )
            }

            // Cards & ListItems Section
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(text = "Cards & List Items", style = TextStyle.Title)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {}
                ) {
                    Column(modifier = Modifier.padding(MaterialTheme.spacers.medium)) {
                        ListItem(
                            firstLine = "Material 3 Expressive Card",
                            secondLine = "Demonstrating consistent corner radii and spacing.",
                            leadingContent = {
                                IconBox(
                                    icon = Icons.Default.Palette,
                                    contentDescription = "Design System"
                                )
                            }
                        )
                    }
                }
                ListItemPlaceholder()
            }

            // Feedback States Section
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(text = "Feedback & Loading States", style = TextStyle.Title)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
                ) {
                    LoadingIndicator()
                    Text(text = "Loading Component...", style = TextStyle.Body)
                }
                EmptyState(
                    title = "No Items Found",
                    description = "Add new items to see them in this list."
                )
                ErrorState(
                    title = "Network Error",
                    description = "Could not connect to the server.",
                    onRetryClick = {}
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DesignSystemShowcasePanePreview() {
    ExtendedMaterialTheme {
        DesignSystemShowcasePane()
    }
}
