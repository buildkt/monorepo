package com.fabrik.design.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun DynamicComponents(
    topAppBar: TopAppBar,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTopAppBar provides topAppBar,
    ) { content() }
}