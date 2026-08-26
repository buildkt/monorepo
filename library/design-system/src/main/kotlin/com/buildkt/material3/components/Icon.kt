package com.buildkt.material3.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * A themed, opinionated wrapper around Material 3 [androidx.compose.material3.Icon].
 *
 * This component ensures that icons across the application follow the established color palette.
 * It defaults to [LocalContentColor] if no color is specified.
 *
 * @param imageVector [ImageVector] to draw inside this icon.
 * @param contentDescription text used by accessibility services to describe what this icon
 * represents. This should always be provided unless this icon is used for decorative purposes,
 * and does not represent a meaningful action that a user can take. This text should be
 * localized, such as by using [androidx.compose.ui.res.stringResource] or similar.
 * @param modifier the [Modifier] to be applied to this icon.
 * @param tint tint to be applied to [imageVector]. If [Color.Unspecified] is provided, then no
 * tint is applied.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
