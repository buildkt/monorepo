package com.fabrik.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.fabrik.design.component.LocalTopAppBar
import com.fabrik.design.component.TopAppBar

// TODO could be a framework on top of mds
@Composable
fun DynamicLayout(
    topAppBar: TopAppBar,
    screenLayout: ScreenLayout,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTopAppBar provides topAppBar,
        LocalScreenLayout provides screenLayout,
    ) { content() }
}

@Composable
fun DynamicLayout(
    screen: @Composable () -> Unit,
    modal: @Composable () -> Unit,
) {
    when (DynamicLayout.screenLayout) {
        ScreenLayout.Scaffold -> screen()
        ScreenLayout.Modal -> modal()
    }
}

object DynamicLayout {

    val screenLayout: ScreenLayout
        @Composable get() = LocalScreenLayout.current

    val topAppBar: TopAppBar
        @Composable get() = LocalTopAppBar.current

}

enum class ScreenLayout { Scaffold, Modal }

private val LocalScreenLayout = staticCompositionLocalOf { ScreenLayout.Scaffold }