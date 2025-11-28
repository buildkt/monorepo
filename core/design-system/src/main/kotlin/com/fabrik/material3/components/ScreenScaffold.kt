package com.fabrik.material3.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * A high-level, opinionated screen scaffold that standardizes the layout for most feature screens
 * within a Fabrik application.
 *
 * This component encapsulates a `Scaffold`, a `TopAppBar`, and a full-screen loading indicator,
 * providing a consistent structure for loading states, navigation, and content display.
 * It simplifies feature development by handling the common screen boilerplate.
 *
 * This overload is a convenience wrapper that uses the standard [TopAppBar] with a title.
 *
 * @param modifier The [Modifier] to be applied to the underlying `Scaffold`.
 * @param title The text to be displayed in the `TopAppBar`.
 * @param isLoading Whether the screen is in a loading state. When `true`, a centered
 * [CircularProgressIndicator] is displayed over the content area. Defaults to `false`.
 * @param onBackClicked An optional callback to be invoked when the back navigation icon in the
 * `TopAppBar` is clicked. If `null`, the navigation icon is not shown.
 * @param bottomBar The composable to be used as the bottom bar of the screen.
 * @param floatingActionButton An optional composable for a floating action button.
 * @param snackbarHostState An optional state for showing snackbars.
 * @param content The main content of the screen to be displayed when not loading. It is provided
 * with a `PaddingValues` that accounts for the `TopAppBar`'s height.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    title: String,
    isLoading: Boolean = false,
    onBackClicked: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    ScreenScaffold(
        modifier = modifier,
        isLoading = isLoading,
        topBar = { TopAppBar(title = title, onBackClicked = onBackClicked,) },
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHostState = snackbarHostState,
        content = content,
    )
}

/**
 * A foundational screen scaffold that provides a consistent structure for content,
 * loading states, and common UI elements like top bars and snackbars.
 *
 * This component uses a [Crossfade] animation to switch between the main [content] and a
 * full-screen [CircularProgressIndicator] based on the [isLoading] flag. It simplifies
 * handling of asynchronous data loading states at the screen level.
 *
 * @param modifier The [Modifier] to be applied to the underlying `Scaffold`.
 * @param isLoading Whether the screen is in a loading state. When `true`, a centered
 * [CircularProgressIndicator] is displayed, hiding the main content. Defaults to `false`.
 * @param topBar A composable function for the top app bar of the screen.
 * @param bottomBar A composable function for the bottom app bar of the screen.
 * @param floatingActionButton A composable function for the floating action button.
 * @param snackbarHostState The [SnackbarHostState] to be used for showing snackbars
 * within this scaffold.
 * @param content The main content of the screen to be displayed when not loading. It is provided
 * with a `PaddingValues` that accounts for the space occupied by the top and bottom bars.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = FabPosition.End,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        Crossfade(
            targetState = isLoading,
            animationSpec = tween(durationMillis = 300),
            label = "ScreenScaffoldLoading",
        ) { screenIsLoading ->
            if (screenIsLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                content(paddingValues)
            }
        }
    }
}
