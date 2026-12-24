package com.buildkt.material3.showcase.desktop

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.showcase.ShowcaseContent
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.desktop.resources.Res
import com.buildkt.material3.showcase.desktop.resources.design_system_showcase_desktop_dark_theme_label
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

/** The shared showcase panes with their list as a sidebar, where the phone app has a home screen and a back button. */
@Composable
internal fun ShowcaseDesktopApp(initialDarkTheme: Boolean = isSystemInDarkTheme()) {
    var darkTheme by remember { mutableStateOf(initialDarkTheme) }
    var currentPane by remember { mutableStateOf(ShowcasePane.Buttons) }

    ExtendedMaterialTheme(darkTheme = darkTheme) {
        PermanentNavigationDrawer(
            drawerContent = {
                Sidebar(
                    currentPane = currentPane,
                    onPaneSelected = { currentPane = it },
                    darkTheme = darkTheme,
                    onDarkThemeChanged = { darkTheme = it },
                )
            },
        ) {
            ShowcaseContent(pane = currentPane, onNavigate = { currentPane = it }, showBack = false)
        }
    }
}

@Composable
private fun Sidebar(
    currentPane: ShowcasePane,
    onPaneSelected: (ShowcasePane) -> Unit,
    darkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit,
) {
    PermanentDrawerSheet(modifier = Modifier.width(280.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacers.small),
        ) {
            Text(
                text = ShowcasePane.Home.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(MaterialTheme.spacers.medium),
            )
            ShowcasePane.entries.filter { it != ShowcasePane.Home }.forEach { pane ->
                NavigationDrawerItem(
                    label = { Text(pane.title) },
                    selected = pane == currentPane,
                    onClick = { onPaneSelected(pane) },
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = darkTheme, role = Role.Switch, onValueChange = onDarkThemeChanged)
                .padding(MaterialTheme.spacers.medium),
        ) {
            Text(
                text = stringResource(Res.string.design_system_showcase_desktop_dark_theme_label),
                modifier = Modifier.weight(1f),
            )
            // The whole row toggles it
            Switch(checked = darkTheme, onCheckedChange = null)
        }
    }
}
