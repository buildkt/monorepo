package com.buildkt.material3.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.buildkt.material3.resources.Res
import com.buildkt.material3.resources.design_system_back
import com.buildkt.material3.resources.design_system_clear
import org.jetbrains.compose.resources.stringResource

/**
 * A themed, opinionated wrapper around Material 3's `TopAppBar`, designed to be the
 * standard app bar within the buildkt design system.
 *
 * @param title The text title to be displayed in the app bar.
 * @param modifier The [Modifier] to be applied to this app bar.
 * @param navigationIcon A composable slot for the navigation icon.
 * @param actions A composable slot for actions to be displayed at the end of the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimaryTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.onPrimary,
        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
        actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
    )

    TopAppBar(
        title = { SurfaceTopAppBarTitle(title = title, color = colors.titleContentColor) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = colors,
    )
}

/**
 * A convenience overload of [TopAppBar] that simplifies the common use case of
 * displaying a back arrow as the navigation icon in a surface background.
 *
 * @param title The text title to be displayed in the app bar.
 * @param onBackClicked The lambda to be invoked when the back arrow is clicked. If this
 *                      lambda is null, the back arrow will not be displayed.
 * @param backArrowIcon The [ImageVector] to use for the back arrow.
 * @param modifier The [Modifier] to be applied to this app bar.
 * @param actions A composable slot for actions to be displayed at the end of the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurfaceTopAppBar(
    title: String,
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backArrowIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { SurfaceTopAppBarTitle(title) },
        modifier = modifier,
        navigationIcon = {
            if (onBackClicked != null) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = backArrowIcon,
                        contentDescription = stringResource(Res.string.design_system_back),
                    )
                }
            }
        },
        actions = actions,
    )
}

/**
 * A convenience overload of [TopAppBar] that simplifies the common use case of
 * displaying a back arrow as the navigation icon in a surface background. This overload
 * accepts a composable lambda for the title, offering more flexibility than the `String` version.
 *
 * @param title The composable slot for the title to be displayed in the app bar.
 * @param onBackClicked The lambda to be invoked when the back arrow is clicked. If this
 *                      is null, the back arrow will not be displayed.
 * @param modifier The [Modifier] to be applied to this app bar.
 * @param backArrowIcon The [ImageVector] to use for the back arrow icon. Defaults to
 *                      [Icons.AutoMirrored.Filled.ArrowBack].
 * @param actions A composable slot for actions to be displayed at the end of the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurfaceTopAppBar(
    title: @Composable () -> Unit,
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backArrowIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = title,
        modifier = modifier,
        navigationIcon = {
            if (onBackClicked != null) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = backArrowIcon,
                        contentDescription = stringResource(Res.string.design_system_back),
                    )
                }
            }
        },
        actions = actions,
    )
}

/**
 * A composable function that renders a standardized text title for a `TopAppBar`.
 * This is primarily intended for use within the `title` slot of a `TopAppBar`.
 *
 * @param title The string to be displayed as the title.
 * @param textStyle The [TextStyle] to apply to the title text. Defaults to a headline style.
 * @param color The [Color] to apply to the title text. It defaults to a color appropriate for the
 *              provided [textStyle].
 */
@Composable
fun SurfaceTopAppBarTitle(
    title: String,
    textStyle: TextStyle = TextStyle.Headline,
    color: Color = textStyle.defaultColor(),
) {
    Text(text = title, style = textStyle, color = color)
}

@Composable
fun SurfaceTopAppBarSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onBackClicked: (() -> Unit)? = null,
    backArrowIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
) {
    androidx.compose.material3.TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(text = placeholder) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        leadingIcon = if (onBackClicked != null) {
            {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = backArrowIcon,
                        contentDescription = stringResource(Res.string.design_system_back),
                    )
                }
            }
        } else {
            null
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(Res.string.design_system_clear)
                    )
                }
            }
        }
    )
}
