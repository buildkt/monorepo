package com.buildkt.material3.bootstrap.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle

@Composable
fun ListItem(
    firstLine: String,
    modifier: Modifier = Modifier,
    secondLine: String? = null,
    thirdLine: String? = null,
    onClick: (() -> Unit)? = null,
    leadingContent: @Composable (RowScope.() -> Unit)? = null,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
) {
    ListItem(
        modifier = modifier,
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
    Column {
        ListItem(
            firstLine = "Ilpendamstraat 10",
            secondLine = "Zaandam",
            thirdLine = "The Netherlands",
        )
    }
}
