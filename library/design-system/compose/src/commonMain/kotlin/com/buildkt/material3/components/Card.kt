package com.buildkt.material3.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A themed, opinionated wrapper around Material 3 [Card]s.
 *
 * This component uses the design system's expressive shape and spacing tokens to provide
 * a consistent look for containers across the application.
 *
 * @param modifier The [Modifier] to be applied to this card.
 * @param containerColor The background color of the card. Defaults to `MaterialTheme.colorScheme.surfaceVariant`.
 * @param contentColor The content color of the card. Defaults to `MaterialTheme.colorScheme.onSurfaceVariant`.
 * @param onClick An optional callback to be invoked when the card is clicked.
 * @param content The composable content to be displayed inside the card.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            shape = MaterialTheme.shapes.large,
            content = content
        )
    } else {
        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            shape = MaterialTheme.shapes.large,
            content = content
        )
    }
}
