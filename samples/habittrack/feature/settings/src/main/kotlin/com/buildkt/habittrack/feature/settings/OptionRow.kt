package com.buildkt.habittrack.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.buildkt.material3.components.Text
import com.buildkt.material3.tokens.spacers

/** One choice of several. The whole row selects it, and the radio button shows whether it's selected. */
@Composable
internal fun OptionRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = MaterialTheme.spacers.medium, vertical = MaterialTheme.spacers.small),
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent()
        Text(text = text, modifier = Modifier.weight(weight = 1f), maxLines = 2)
        RadioButton(selected = selected, onClick = null) // The row handles the click
    }
}

/** A circle with a palette's main colors. Decorative: the row names the palette. */
@Composable
internal fun PaletteSwatch(colors: ColorScheme, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size = 40.dp)) {
        drawArc(color = colors.primary, startAngle = 180f, sweepAngle = 180f, useCenter = true)
        drawArc(color = colors.tertiary, startAngle = 0f, sweepAngle = 90f, useCenter = true)
        drawArc(color = colors.primaryContainer, startAngle = 90f, sweepAngle = 90f, useCenter = true)
    }
}
