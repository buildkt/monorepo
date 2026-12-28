package com.buildkt.material3.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/**
 * A themed, opinionated wrapper around Material 3 [androidx.compose.material3.FloatingActionButton].
 *
 * This component uses the design system's expressive shape scale (20dp corner radius) to achieve
 * a modern and consistent look.
 *
 * @param onClick callback invoked when this FAB is clicked.
 * @param modifier [Modifier] to be applied to this FAB.
 * @param shape shape of this FAB. Defaults to [MaterialTheme.shapes.medium] (expressive).
 * @param containerColor the color used for the background of this FAB.
 * @param contentColor the preferred color for content inside this FAB.
 * @param content the content of this FAB, typically an [Icon].
 */
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    content: @Composable () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content
    )
}
