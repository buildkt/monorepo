package com.buildkt.material3.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers

/**
 * A highly reusable and composable list item component for the buildkt design system.
 *
 * It provides a standardized structure for rows within a `LazyColumn`, ensuring visual consistency
 * across different feature screens. It is built with slots to offer maximum flexibility for
 * its leading, main, and trailing content.
 *
 * @param modifier The [Modifier] to be applied to the root of the list item.
 * @param showDivider true to show a horizontal divider below the row, false to hide it
 * @param onClick An optional callback to be invoked when the list item is clicked. If provided,
 *                the item will have a clickable effect.
 * @param leadingContent An optional composable slot for content to be displayed at the start of the
 *                       list item, typically an `Icon` or `Avatar`.
 * @param trailingContent An optional composable slot for content to be displayed at the end of the
 *                        list item, such as a `Switch`, `Checkbox`, or trailing icon.
 * @param content The main content of the list item, typically containing one or more `Text`
 *                composables for the title and subtitle. This content will occupy the central
 *                space of the row.
 */
@Composable
fun ListItem(
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    leadingContent: @Composable (RowScope.() -> Unit)? = null,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.medium)

            .fillMaxWidth()
            .then(other = clickableModifier),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.extraSmall),
    ) {
        Row(
            modifier = Modifier.defaultMinSize(minHeight = MaterialTheme.spacers.extraLarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(width = MaterialTheme.spacers.medium))
            }

            // Main content area that takes up the available space
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.extraSmall),
            ) {
                content()
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(width = MaterialTheme.spacers.medium))
                trailingContent()
            }
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

/**
 * A convenience overload of [ListItem] that provides a standard layout for up to three lines of text.
 *
 * @param firstLine The primary text to be displayed.
 * @param modifier The [Modifier] to be applied to the root of the list item.
 * @param showDivider true to show a horizontal divider below the row, false to hide it
 * @param secondLine An optional secondary line of text.
 * @param thirdLine An optional tertiary line of text.
 * @param onClick An optional callback to be invoked when the list item is clicked.
 * @param leadingContent An optional composable slot for content to be displayed at the start.
 * @param trailingContent An optional composable slot for content to be displayed at the end.
 */
@Composable
fun ListItem(
    firstLine: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
    secondLine: String? = null,
    thirdLine: String? = null,
    onClick: (() -> Unit)? = null,
    leadingContent: @Composable (RowScope.() -> Unit)? = null,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
) {
    ListItem(
        modifier = modifier,
        showDivider = showDivider,
        onClick = onClick,
        trailingContent = trailingContent,
        leadingContent = leadingContent,
        content = {
            Text(
                text = firstLine,
                style = TextStyle.Body,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (secondLine != null) {
                Text(
                    text = secondLine,
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (thirdLine != null) {
                Text(
                    text = thirdLine,
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun ListItemPreview() = ExtendedMaterialTheme {
    Column(
        modifier = Modifier.background(color = MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)
    ) {
        ListItem(
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Address",
                    modifier = Modifier.size(size = 24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            trailingContent = {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit address",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            content = {
                Text(
                    text = "Ilpendamstraat 10",
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Zaandam",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )

        ListItem(
            showDivider = true,
            content = {
                Text(
                    text = "Ilpendamstraat 10",
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
        )

        ListItem(
            trailingContent = {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit address",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            content = {
                Text(
                    text = "Ilpendamstraat 10",
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Zaandam",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
    }
}
