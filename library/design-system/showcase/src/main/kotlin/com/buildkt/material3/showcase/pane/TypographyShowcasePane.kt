package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Body
import com.buildkt.material3.components.TextStyle.BodySubtle
import com.buildkt.material3.components.TextStyle.Display
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.components.TextStyle.Label
import com.buildkt.material3.components.TextStyle.Title
import com.buildkt.material3.showcase.R
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.tokens.spacers

@Composable
fun TypographyShowcasePane(
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.Typography.title,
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
                    text = stringResource(id = R.string.design_system_showcase_typography_display),
                    style = Display
                )
                Text(
                    text = stringResource(id = R.string.design_system_showcase_typography_headline),
                    style = Headline
                )
                Text(
                    text = stringResource(id = R.string.design_system_showcase_typography_title),
                    style = Title
                )
                Text(
                    text = stringResource(id = R.string.design_system_showcase_typography_body),
                    style = Body
                )
                Text(
                    text = stringResource(id = R.string.design_system_showcase_typography_body_subtle),
                    style = BodySubtle
                )
                Text(
                    text = stringResource(id = R.string.design_system_showcase_typography_label),
                    style = Label
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TypographyShowcasePanePreview() {
    ExtendedMaterialTheme {
        TypographyShowcasePane(onBackClicked = {})
    }
}
