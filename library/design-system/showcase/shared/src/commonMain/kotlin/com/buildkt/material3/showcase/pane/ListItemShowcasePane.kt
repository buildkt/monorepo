package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.IconBox
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ListItemPlaceholder
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.resources.Res
import com.buildkt.material3.showcase.resources.design_system_showcase_listitem_first_line
import com.buildkt.material3.showcase.resources.design_system_showcase_listitem_second_line
import com.buildkt.material3.showcase.resources.design_system_showcase_listitem_skeleton_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_listitem_standard_headline
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

@Composable
fun ListItemShowcasePane(
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.ListItems.title,
        onBackClicked = onBackClicked,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacers.medium)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.large)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_listitem_standard_headline),
                    style = Headline
                )
                ListItem(
                    firstLine = stringResource(Res.string.design_system_showcase_listitem_first_line),
                    secondLine = stringResource(Res.string.design_system_showcase_listitem_second_line),
                    leadingContent = {
                        IconBox(
                            icon = Icons.Default.Person,
                            contentDescription = "User"
                        )
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_listitem_skeleton_headline),
                    style = Headline
                )
                ListItemPlaceholder()
                ListItemPlaceholder()
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ListItemShowcasePanePreview() {
    ExtendedMaterialTheme {
        ListItemShowcasePane(onBackClicked = {})
    }
}
