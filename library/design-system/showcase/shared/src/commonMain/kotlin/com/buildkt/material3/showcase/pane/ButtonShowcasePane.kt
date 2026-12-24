package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle.Outlined
import com.buildkt.material3.components.ButtonStyle.Primary
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.resources.Res
import com.buildkt.material3.showcase.resources.design_system_showcase_button_disabled_and_loading_state_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_button_disabled_button_label
import com.buildkt.material3.showcase.resources.design_system_showcase_button_loading_button_label
import com.buildkt.material3.showcase.resources.design_system_showcase_button_outlined_button_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_button_outlined_button_label
import com.buildkt.material3.showcase.resources.design_system_showcase_button_primary_button_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_button_primary_button_label
import com.buildkt.material3.showcase.resources.design_system_showcase_button_with_icon_button_label
import com.buildkt.material3.showcase.resources.design_system_showcase_button_with_icon_headline
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

@Composable
fun ButtonShowcasePane(
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.Buttons.title,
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
                    text = stringResource(Res.string.design_system_showcase_button_primary_button_headline),
                    style = Headline
                )
                Button(
                    text = stringResource(Res.string.design_system_showcase_button_primary_button_label),
                    onClick = {},
                    style = Primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_button_outlined_button_headline),
                    style = Headline
                )
                Button(
                    text = stringResource(Res.string.design_system_showcase_button_outlined_button_label),
                    onClick = {},
                    style = Outlined
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_button_with_icon_headline),
                    style = Headline
                )
                Button(
                    text = stringResource(Res.string.design_system_showcase_button_with_icon_button_label),
                    onClick = {},
                    leadingIcon = Icons.Default.Add
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(
                        Res.string.design_system_showcase_button_disabled_and_loading_state_headline
                    ),
                    style = Headline
                )
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                    Button(
                        text = stringResource(Res.string.design_system_showcase_button_disabled_button_label),
                        onClick = {},
                        enabled = false
                    )
                    Button(
                        text = stringResource(Res.string.design_system_showcase_button_loading_button_label),
                        onClick = {},
                        isLoading = true
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ButtonShowcasePanePreview() {
    ExtendedMaterialTheme {
        ButtonShowcasePane(onBackClicked = {})
    }
}
