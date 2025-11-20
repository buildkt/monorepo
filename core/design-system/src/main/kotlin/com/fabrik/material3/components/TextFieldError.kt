package com.fabrik.material3.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers

@Composable
fun TextFieldError(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier.padding(top = MaterialTheme.spacers.extraSmall)
    )
}

@Preview(showBackground = true)
@Composable
internal fun TextFieldErrorPreview() {
    ExtendedMaterialTheme {
        TextFieldError(text = "TextField error")
    }
}
