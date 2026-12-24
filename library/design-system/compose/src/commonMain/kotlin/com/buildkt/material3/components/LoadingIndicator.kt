package com.buildkt.material3.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers

/**
 * A themed, opinionated wrapper for Material 3 Expressive's `LoadingIndicator`,
 * designed for displaying a prominent loading state.
 *
 * This component renders an expressive fluid-polygon progress indicator and optional supporting text
 * within a semi-transparent, rounded surface (HUD-style). It's ideal for overlaying on top of
 * content when a blocking operation is in progress.
 *
 * @param modifier The [Modifier] to be applied to the container Box.
 * @param supportingText Optional text to display below the progress indicator.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Use a Surface to create a modern HUD (Heads-Up Display) effect.
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier =
                Modifier.padding(
                    horizontal = MaterialTheme.spacers.large,
                    vertical = MaterialTheme.spacers.medium,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
            ) {
                androidx.compose.material3.LoadingIndicator(
                    modifier = Modifier.size(size = MaterialTheme.spacers.extraLarge),
                    color = MaterialTheme.colorScheme.primary,
                )

                if (supportingText != null) {
                    Text(
                        text = supportingText,
                        style = TextStyle.BodySubtle,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun Preview() {
    ExtendedMaterialTheme {
        Surface { LoadingIndicator() }
    }
}

@PreviewLightDark
@Composable
private fun WithTextPreview() {
    ExtendedMaterialTheme {
        Surface { LoadingIndicator(supportingText = "Loading data...") }
    }
}
