@file:OptIn(ExperimentalMaterial3Api::class)

package com.fabrik.material3.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark

@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) }
    )
}

@Composable
fun TopAppBarPrimary(
    title: String,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) }
    )
}

@Composable
fun DynamicTopAppBar(
    title: String,
    modifier: Modifier = Modifier
) {
    val topAppBar = LocalTopAppBar.current

    when (topAppBar) {
        TopAppBar.Primary -> TopAppBarPrimary(title, modifier)
        TopAppBar.Default -> TopAppBar(title, modifier)
    }
}

enum class TopAppBar { Primary, Default }

internal val LocalTopAppBar = staticCompositionLocalOf { TopAppBar.Default }

@PreviewLightDark
@Composable
private fun TopAppBarPreview() {
    Column {
        TopAppBar(title = "Title")
        TopAppBarPrimary(title = "Title")
    }
}
