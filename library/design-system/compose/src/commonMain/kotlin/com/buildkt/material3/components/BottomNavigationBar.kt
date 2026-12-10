package com.buildkt.material3.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme

@Composable
fun BottomNavigationBar(
    navigationBarItem1: @Composable RowScope.() -> Unit,
    navigationBarItem2: @Composable RowScope.() -> Unit,
    navigationBarItem3: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = NavigationBarDefaults.windowInsets,
) {
    NavigationBar(
        modifier = modifier,
        windowInsets = windowInsets
    ) {
        navigationBarItem1()
        navigationBarItem2()
        navigationBarItem3()
    }
}

@Composable
fun RowScope.NavigationBarItem(
    onClick: () -> Unit,
    label: String? = null,
    icon: ImageVector,
    selected: Boolean = false,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
            )
        },
        label = if (label != null) {
            { Text(text = label) }
        } else {
            null
        }
    )
}

@PreviewLightDark
@Composable
fun BottomNavigationBarPreview() = ExtendedMaterialTheme {
    BottomNavigationBar(
        navigationBarItem1 = {
            NavigationBarItem(
                onClick = {},
                label = "Home",
                icon = Icons.Default.Home,
                selected = true,
            )
        },
        navigationBarItem2 = {
            NavigationBarItem(
                onClick = {},
                label = "Search",
                icon = Icons.Default.Search,
                selected = false,
            )
        },
        navigationBarItem3 = {
            NavigationBarItem(
                onClick = {},
                label = "Settings",
                icon = Icons.Default.Settings,
                selected = false,
            )
        }
    )
}
