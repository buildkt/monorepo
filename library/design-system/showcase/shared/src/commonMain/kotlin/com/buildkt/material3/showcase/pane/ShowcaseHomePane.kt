package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons.AutoMirrored.Filled
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.resources.Res
import com.buildkt.material3.showcase.resources.design_system_showcase_home_screen_subtitle
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShowcaseHomePane(
    onNavigateToScreen: (ShowcasePane) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.Home.title,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacers.medium)
                .verticalScroll(rememberScrollState())
        ) {
            ShowcasePane.entries.filter { it != ShowcasePane.Home }.forEach { screen ->
                ListItem(
                    firstLine = screen.title,
                    secondLine = stringResource(Res.string.design_system_showcase_home_screen_subtitle),
                    trailingContent = {
                        Icon(imageVector = Filled.ArrowForward, contentDescription = "Open")
                    },
                    modifier = Modifier.clickable { onNavigateToScreen(screen) }
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ShowcaseHomePanePreview() {
    ExtendedMaterialTheme {
        ShowcaseHomePane(onNavigateToScreen = {})
    }
}
