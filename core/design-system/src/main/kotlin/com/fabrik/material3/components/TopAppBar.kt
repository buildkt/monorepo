package com.fabrik.material3.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.fabrik.material3.ExtendedMaterialTheme

/**
 * A themed, opinionated wrapper around Material 3's `TopAppBar`, designed to be the
 * standard app bar within the Fabrik design system.
 *
 * This component simplifies TopAppBar usage by being pre-configured with colors from
 * [ExtendedMaterialTheme]. It provides clear slots for a title, a navigation icon,
 * and action items, ensuring a consistent look and feel across all screens.
 *
 * A common use case is to provide a back button for the navigation icon. For this,
 * see the convenience overload that accepts an `onBackClicked` lambda.
 *
 * @param title The text title to be displayed in the app bar.
 * @param modifier The [Modifier] to be applied to this app bar.
 * @param navigationIcon A composable slot for the navigation icon. This is typically
 *                       an [IconButton]. See overload for automatic back arrow.
 * @param actions A composable slot for actions to be displayed at the end of the app bar.
 *                This is a [RowScope], so multiple [IconButton]s can be placed here.
 * @param colors The [TopAppBarColors] to be used. Defaults to colors from the theme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.onPrimary,
        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
        actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
    )
) {
    TopAppBar(
        title = { Text(text = title) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = colors,
    )
}

/**
 * A convenience overload of [FabrikTopAppBar] that simplifies the common use case of
 * displaying a back arrow as the navigation icon.
 *
 * @param title The text title to be displayed in the app bar.
 * @param onBackClicked The lambda to be invoked when the back arrow is clicked. If this
 *                      lambda is null, the back arrow will not be displayed.
 * @param backArrowIcon The [ImageVector] to use for the back arrow. Defaults to Material's
 *                      auto-mirrored `ArrowBack` icon.
 * @param modifier The [Modifier] to be applied to this app bar.
 * @param actions A composable slot for actions to be displayed at the end of the app bar.
 * @param colors The [TopAppBarColors] to be used. Defaults to colors from the theme.
 */
@Composable
fun TopAppBar(
    title: String,
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backArrowIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.onPrimary,
        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
        actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
    )
) {
    TopAppBar(
        title = title,
        modifier = modifier,
        navigationIcon = {
            if (onBackClicked != null) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = backArrowIcon,
                        contentDescription = "Back" // Recommended for accessibility
                    )
                }
            }
        },
        actions = actions,
        colors = colors
    )
}
