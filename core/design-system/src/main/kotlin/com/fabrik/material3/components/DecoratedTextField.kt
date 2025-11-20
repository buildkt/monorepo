package com.fabrik.material3.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers

@Composable
fun DecoratedTextField(
    textField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    helperText: (@Composable () -> Unit)? = null,
    error: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier) {
        label?.let { label ->
            label()
            Spacer(Modifier.height(height = MaterialTheme.spacers.small))
        }
        textField()
        if (isError) {
            error?.let { it() }
        }
        helperText?.let { it() }
    }
}

@Preview(showBackground = true)
@Composable
internal fun DecoratedTextFieldPreview() {
    ExtendedMaterialTheme {
        Column {
            DecoratedTextField(
                isError = false,
                label = { TextFieldLabel(text = "Label") },
                textField = {
                    TextField(
                        value = "",
                        onValueChange = { },
                        isError = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                helperText = { TextFieldHelperText(text = "Helper text") },
            )

            DecoratedTextField(
                isError = true,
                label = { TextFieldLabel(text = "Label") },
                textField = {
                    TextField(
                        value = "",
                        onValueChange = { },
                        isError = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                helperText = { TextFieldHelperText(text = "Helper text") },
                error = { TextFieldError(text = "Error") }
            )
        }
    }
}
