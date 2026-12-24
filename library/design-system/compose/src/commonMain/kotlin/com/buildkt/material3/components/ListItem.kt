package com.buildkt.material3.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ListItemDefaults as MaterialListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
 * For a modern, expressive UI, group related list items into sections using the [Card] component.
 * When doing so, ensure the list items themselves have a transparent background to respect the card's styling.
 *
 * @param modifier The [Modifier] to be applied to the root of the list item.
 * @param enabled Whether the list item is enabled.
 * @param onClick An optional callback to be invoked when the list item is clicked. If provided,
 *                the item will have a clickable effect.
 * @param leadingContent An optional composable slot for content to be displayed at the start of the
 *                       list item, typically an `Icon` or `Avatar`.
 * @param trailingContent An optional composable slot for content to be displayed at the end of the
 *                        list item, such as a `Switch`, `Checkbox`, or trailing icon.
 * @param content The main content of the list item, typically containing one or more `Text`
 *                composables for the title and subtitle. This content will occupy the central
 *                space of the row.
 * @param supportingContent An optional composable slot for content to be displayed below the [content].
 * @param overlineContent An optional composable slot for content to be displayed above the [content].
 * @param colors The colors to be used for the list item.
 */
@Composable
fun ListItem(
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    overlineContent: @Composable (() -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors(),
) {
    Card(
        onClick = if (enabled) onClick else null,
        modifier = modifier,
        containerColor = colors.containerColor,
    ) {
        androidx.compose.material3.ListItem(
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            headlineContent = content,
            supportingContent = supportingContent,
            overlineContent = overlineContent,
            colors = MaterialListItemDefaults.colors(
                containerColor = Color.Transparent,
                headlineColor = colors.headlineColor,
                leadingIconColor = colors.leadingIconColor,
                overlineColor = colors.overlineColor,
                supportingColor = colors.supportingTextColor,
                trailingIconColor = colors.trailingIconColor,
                disabledHeadlineColor = colors.disabledHeadlineColor,
                disabledLeadingIconColor = colors.disabledLeadingIconColor,
                disabledTrailingIconColor = colors.disabledTrailingIconColor,
            ),
        )
    }
}

/**
 * A convenience overload of [ListItem] that provides a standard layout for up to three lines of text.
 *
 * @param firstLine The primary text to be displayed.
 * @param modifier The [Modifier] to be applied to the root of the list item.
 * @param enabled Whether the list item is enabled.
 * @param secondLine An optional secondary line of text.
 * @param thirdLine An optional tertiary line of text.
 * @param onClick An optional callback to be invoked when the list item is clicked.
 * @param leadingContent An optional composable slot for content to be displayed at the start.
 * @param trailingContent An optional composable slot for content to be displayed at the end.
 * @param colors The colors to be used for the list item.
 */
@Composable
fun ListItem(
    firstLine: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secondLine: String? = null,
    thirdLine: String? = null,
    onClick: (() -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors(),
) {
    ListItem(
        modifier = modifier,
        enabled = enabled,
        onClick = onClick,
        trailingContent = trailingContent,
        leadingContent = leadingContent,
        colors = colors,
        content = {
            Text(
                text = firstLine,
                style = TextStyle.Body,
                color = colors.headlineColor,
            )
        },
        supportingContent = {
            Column {
                if (secondLine != null) {
                    Text(
                        text = secondLine,
                        style = TextStyle.BodySubtle,
                        color = colors.supportingTextColor,
                    )
                }

                if (thirdLine != null) {
                    Text(
                        text = thirdLine,
                        style = TextStyle.BodySubtle,
                        color = colors.supportingTextColor,
                    )
                }
            }
        },
    )
}

/**
 * Represents the colors used by a [ListItem] in different states.
 *
 * @param containerColor the container color of this [ListItem]
 * @param headlineColor the color of this [ListItem]'s headline text
 * @param leadingIconColor the color of this [ListItem]'s leading icon
 * @param overlineColor the color of this [ListItem]'s overline text
 * @param supportingTextColor the color of this [ListItem]'s supporting text
 * @param trailingIconColor the color of this [ListItem]'s trailing icon
 * @param disabledHeadlineColor the color of this [ListItem]'s headline text when it is disabled
 * @param disabledLeadingIconColor the color of this [ListItem]'s leading icon when it is disabled
 * @param disabledTrailingIconColor the color of this [ListItem]'s trailing icon when it is disabled
 */
@Immutable
class ListItemColors(
    val containerColor: Color,
    val headlineColor: Color,
    val leadingIconColor: Color,
    val overlineColor: Color,
    val supportingTextColor: Color,
    val trailingIconColor: Color,
    val disabledHeadlineColor: Color,
    val disabledLeadingIconColor: Color,
    val disabledTrailingIconColor: Color,
)

/**
 * Contains default values used by [ListItem].
 */
object ListItemDefaults {
    /**
     * Creates a [ListItemColors] that represents the default colors used in a [ListItem].
     *
     * @param containerColor the container color of this [ListItem]
     * @param headlineColor the color of this [ListItem]'s headline text
     * @param leadingIconColor the color of this [ListItem]'s leading content
     * @param overlineColor the color of this [ListItem]'s overline text
     * @param supportingTextColor the color of this [ListItem]'s supporting text
     * @param trailingIconColor the color of this [ListItem]'s trailing content
     * @param disabledHeadlineColor the color of this [ListItem]'s headline text when it is disabled
     * @param disabledLeadingIconColor the color of this [ListItem]'s leading icon when it is disabled
     * @param disabledTrailingIconColor the color of this [ListItem]'s trailing icon when it is disabled
     */
    @Composable
    fun colors(
        containerColor: Color = Color.Transparent,
        headlineColor: Color = MaterialTheme.colorScheme.onSurface,
        leadingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        overlineColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        supportingTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        trailingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledHeadlineColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        disabledLeadingIconColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        disabledTrailingIconColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
    ): ListItemColors = ListItemColors(
        containerColor = containerColor,
        headlineColor = headlineColor,
        leadingIconColor = leadingIconColor,
        overlineColor = overlineColor,
        supportingTextColor = supportingTextColor,
        trailingIconColor = trailingIconColor,
        disabledHeadlineColor = disabledHeadlineColor,
        disabledLeadingIconColor = disabledLeadingIconColor,
        disabledTrailingIconColor = disabledTrailingIconColor,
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
            },
            supportingContent = {
                Text(
                    text = "Zaandam",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )

        ListItem(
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
            },
            supportingContent = {
                Text(
                    text = "Zaandam",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )

        ListItem(
            firstLine = "First line",
            secondLine = "Second line",
            thirdLine = "Third line"
        )
    }
}

@PreviewLightDark
@Composable
private fun NestedListItemPreview() = ExtendedMaterialTheme {
    Column(
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.background)
            .padding(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        Text(text = "Nested in Card (Fixed)", style = TextStyle.Title)
        Card {
            Column(modifier = Modifier.padding(all = MaterialTheme.spacers.small)) {
                ListItem(
                    firstLine = "Transparent Background",
                    secondLine = "Respects parent card color",
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
                ListItem(
                    firstLine = "Default Background",
                    secondLine = "Overrides parent card color",
                )
            }
        }
    }
}
