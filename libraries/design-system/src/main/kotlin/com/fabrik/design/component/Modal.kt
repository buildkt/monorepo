package com.fabrik.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Modal(
    modifier: Modifier = Modifier,
    topAppBar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
    ) {
        topAppBar?.invoke()
        content()
    }
}