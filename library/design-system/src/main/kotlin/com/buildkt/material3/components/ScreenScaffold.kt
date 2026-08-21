package com.buildkt.material3.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A high-level, opinionated screen scaffold that standardizes the layout for most feature screens
 * within a buildkt application.
 *
 * This component encapsulates a `Scaffold`, a `TopAppBar`, and a full-screen loading indicator,
 * providing a consistent structure for loading states, navigation, and content display.
 * It simplifies feature development by handling the common screen boilerplate.
 *
 * @param modifier The [Modifier] to be applied to the underlying `Scaffold`.
 * @param title The text to be displayed in the `TopAppBar`.
 * @param isLoading Whether the screen is in a loading state. When `true`, a centered
 * [LoadingIndicator] is displayed over the content area. Defaults to `false`.
 * @param onBackClicked An optional callback to be invoked when the back navigation icon in the
 * `TopAppBar` is clicked. If `null`, the navigation icon is not shown.
 * @param floatingActionButton An optional composable for a floating action button.
 * @param snackbarHostState An optional state for showing snackbars.
 * @param content The main content of the screen to be displayed when not loading.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    title: String = "",
    isLoading: Boolean = false,
    onBackClicked: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Scaffold(
            topBar = if (title.isNotEmpty()) {
                {
                    SurfaceTopAppBar(title = title, onBackClicked = onBackClicked, actions = actions)
                }
            } else {
                { }
            },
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
                    LoadingIndicator()
                } else {
                    Box(
                        modifier = Modifier
                            .padding(paddingValues)
                            .consumeWindowInsets(paddingValues)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * A high-level, opinionated screen scaffold that provides a consistent structure for most
 * screens within an application.
 *
 * This component wraps the Material 3 `Scaffold` and integrates a `TopAppBar`, a `SnackbarHost`,
 * and a cross-fading loading state, simplifying the boilerplate required for common screen layouts.
 * It's designed to handle loading states gracefully by displaying a full-screen
 * [LoadingIndicator] instead of the main content.
 *
 * @param modifier The [Modifier] to be applied to the underlying `Scaffold`.
 * @param topbar The `TopAppBar`.
 * @param isLoading A boolean that controls the loading state. When `true`, a centered
 * [LoadingIndicator] is displayed over the content area. When `false`, the main [content] is shown.
 * Defaults to `false`.
 * @param bottomBar An optional composable for the bottom app bar.
 * @param floatingActionButton An optional composable for the floating action button.
 * @param snackbarHostState The state for the `SnackbarHost`, used to show snackbars. A default
 * `SnackbarHostState` is created if none is provided.
 * @param content The main composable content of the screen, displayed when `isLoading` is `false`.
 * The content is provided within a `Box` that respects the padding values from the `Scaffold`.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    topbar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Scaffold(
            topBar = topbar,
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
                    LoadingIndicator()
                } else {
                    Box(
                        modifier = Modifier
                            .padding(paddingValues)
                            .consumeWindowInsets(paddingValues)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}
