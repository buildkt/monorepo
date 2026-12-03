package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.IconBox
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.R
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.tokens.spacers

@Composable
fun CardShowcasePane(
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.Cards.title,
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
                    text = stringResource(id = R.string.design_system_showcase_card_clickeable_card_headline),
                    style = Headline
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {}
                ) {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.spacers.medium)
                    ) {
                        ListItem(
                            firstLine = stringResource(id = R.string.design_system_showcase_card_interactive_title),
                            secondLine = stringResource(id = R.string.design_system_showcase_card_interactive_subtitle),
                            leadingContent = {
                                IconBox(
                                    icon = Icons.Default.Star,
                                    contentDescription = "Star"
                                )
                            }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(id = R.string.design_system_showcase_card_info_headline),
                    style = Headline
                )
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(MaterialTheme.spacers.medium)) {
                        ListItem(
                            firstLine = stringResource(id = R.string.design_system_showcase_card_static_title),
                            secondLine = stringResource(id = R.string.design_system_showcase_card_static_subtitle),
                            leadingContent = {
                                IconBox(
                                    icon = Icons.Default.Info,
                                    contentDescription = "Info"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CardShowcasePanePreview() {
    ExtendedMaterialTheme {
        CardShowcasePane(onBackClicked = {})
    }
}
