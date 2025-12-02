package com.buildkt.feature.card.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.tokens.spacers

@Composable
fun NavButtons(
    next: @Composable RowScope.() -> Unit,
    back: (@Composable RowScope.() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.End,
        modifier = modifier.fillMaxWidth(),
    ) {
        back?.let { it() }
        Spacer(modifier = Modifier.width(width = MaterialTheme.spacers.small))
        next()
    }
}

@Preview(showBackground = true)
@Composable
internal fun NavButtonsPreview() {
    ExtendedMaterialTheme {
        NavButtons(
            next = { Button(text = "Next", onClick = {}) },
            back = { Button(text = "Back", onClick = {}, style = ButtonStyle.OUTLINED) }
        )
    }
}
