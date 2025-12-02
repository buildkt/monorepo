package com.buildkt.feature.review.presentation.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun StarIcon(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Icon(
        modifier = modifier,
        imageVector = when (selected) {
            true -> Icons.Default.Star
            false -> Icons.Outlined.Star
        },
        contentDescription = when (selected) {
            true -> "Selected star" // TODO handle content description
            false -> "Unselected star" // TODO handle content description
        },
        tint = when (selected) {
            true -> MaterialTheme.colorScheme.onSurface
            false -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
        }
    )
}

@Composable
@Preview
internal fun StarIconPreview() {
    Row {
        StarIcon(selected = false)
        StarIcon(selected = true)
    }
}
