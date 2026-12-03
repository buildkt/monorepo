package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Body
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.R
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.tokens.spacers

@Composable
fun ScreenScaffoldShowcasePane(
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.ScreenScaffold.title,
        onBackClicked = onBackClicked,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacers.medium)
        ) {
            Text(
                text = stringResource(id = R.string.design_system_showcase_scaffold_headline),
                style = Headline
            )
            Text(
                text = stringResource(id = R.string.design_system_showcase_scaffold_description),
                style = Body
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ScreenScaffoldShowcasePanePreview() {
    ExtendedMaterialTheme {
        ScreenScaffoldShowcasePane(onBackClicked = {})
    }
}
