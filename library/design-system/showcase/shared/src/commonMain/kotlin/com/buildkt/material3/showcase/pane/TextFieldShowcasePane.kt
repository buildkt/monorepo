package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.resources.Res
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_error_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_error_label
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_error_message
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_standard_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_standard_label
import com.buildkt.material3.showcase.resources.design_system_showcase_textfield_standard_supporting
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

@Composable
fun TextFieldShowcasePane(
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var standardText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("invalid-email") }

    ScreenScaffold(
        title = ShowcasePane.TextFields.title,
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
                    text = stringResource(Res.string.design_system_showcase_textfield_standard_headline),
                    style = Headline
                )
                TextField(
                    value = standardText,
                    onValueChange = { standardText = it },
                    label = stringResource(Res.string.design_system_showcase_textfield_standard_label),
                    supportingText = stringResource(Res.string.design_system_showcase_textfield_standard_supporting)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_textfield_error_headline),
                    style = Headline
                )
                TextField(
                    value = errorText,
                    onValueChange = { errorText = it },
                    label = stringResource(Res.string.design_system_showcase_textfield_error_label),
                    errorText = stringResource(Res.string.design_system_showcase_textfield_error_message)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TextFieldShowcasePanePreview() {
    ExtendedMaterialTheme {
        TextFieldShowcasePane(onBackClicked = {})
    }
}
