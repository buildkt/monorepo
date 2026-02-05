package com.buildkt.material3.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers

/**
 * A composable that displays an icon centered within a box. This is a convenience wrapper
 * around [Box] with `contentAlignment` set to
 * [Alignment.Center].
 *
 * This component is useful for scenarios where an icon needs to be placed in a layout
 * that requires a specific size, and the icon itself should be centered within that allocated space.
 *
 * Example usage:
 * ```
 * IconBox(
 *     modifier = Modifier.size(48.dp)
 * ) {
 *     Icon(
 *         imageVector = Icons.Default.Favorite,
 *         contentDescription = "Favorite"
 *     )
 * }
 * ```
 *
 * @param modifier The modifier to be applied to the `Box`.
 * @param icon The ImageVector to be centered inside the box.
 * @param contentDescription A description of the icon for accessibility purposes.
 */
@Composable
fun IconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(size = MaterialTheme.spacers.extraLarge)
            .clip(RoundedCornerShape(size = MaterialTheme.spacers.extraSmall))
            .background(color = MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(size = MaterialTheme.spacers.large),
        )
    }
}

@Composable
@PreviewLightDark
private fun IconBoxPreview() {
    ExtendedMaterialTheme {
        IconBox(
            icon = Icons.Default.Favorite,
        )
    }
}
