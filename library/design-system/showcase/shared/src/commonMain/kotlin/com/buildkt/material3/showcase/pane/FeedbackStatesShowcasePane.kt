package com.buildkt.material3.showcase.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle.Body
import com.buildkt.material3.components.TextStyle.Headline
import com.buildkt.material3.showcase.ShowcasePane
import com.buildkt.material3.showcase.resources.Res
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_empty_description
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_empty_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_empty_title
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_error_description
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_error_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_error_title
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_loading_headline
import com.buildkt.material3.showcase.resources.design_system_showcase_feedback_loading_label
import com.buildkt.material3.tokens.spacers
import org.jetbrains.compose.resources.stringResource

@Composable
fun FeedbackStatesShowcasePane(
    onBackClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = ShowcasePane.FeedbackStates.title,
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
                    text = stringResource(Res.string.design_system_showcase_feedback_loading_headline),
                    style = Headline
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
                ) {
                    LoadingIndicator()
                    Text(
                        text = stringResource(Res.string.design_system_showcase_feedback_loading_label),
                        style = Body
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_feedback_empty_headline),
                    style = Headline
                )
                EmptyState(
                    title = stringResource(Res.string.design_system_showcase_feedback_empty_title),
                    description = stringResource(Res.string.design_system_showcase_feedback_empty_description)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                Text(
                    text = stringResource(Res.string.design_system_showcase_feedback_error_headline),
                    style = Headline
                )
                ErrorState(
                    title = stringResource(Res.string.design_system_showcase_feedback_error_title),
                    description = stringResource(Res.string.design_system_showcase_feedback_error_description),
                    onRetryClick = {}
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun FeedbackStatesShowcasePanePreview() {
    ExtendedMaterialTheme {
        FeedbackStatesShowcasePane(onBackClicked = {})
    }
}
