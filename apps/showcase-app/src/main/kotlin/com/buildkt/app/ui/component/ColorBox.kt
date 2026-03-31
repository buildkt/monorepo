package com.buildkt.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.Spacers
import com.buildkt.material3.tokens.spacers

@Composable
fun ColorBox(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(
                color = color,
                shape = MaterialTheme.shapes.medium
            )
            .border(
                color = MaterialTheme.colorScheme.onSurface,
                shape = MaterialTheme.shapes.medium,
                width = MaterialTheme.spacers.colorBoxBorder
            )
            .size(size = MaterialTheme.spacers.large),
    ) {
        content()
    }
}

@Composable
@Preview
private fun ColorBoxPreview() {
    ExtendedMaterialTheme {
        ColorBox(color = MaterialTheme.colorScheme.primary)
    }
}

private val Spacers.colorBoxBorder: Dp
    get() = 1.dp
