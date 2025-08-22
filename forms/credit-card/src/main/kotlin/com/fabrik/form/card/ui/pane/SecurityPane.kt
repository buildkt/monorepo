package com.fabrik.form.card.ui.pane

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.design.component.DecoratedTextField
import com.fabrik.design.component.TextFieldError
import com.fabrik.design.component.TextFieldHint
import com.fabrik.design.component.TextFieldLabel
import com.fabrik.design.theme.Theme
import com.fabrik.design.theme.spacers
import com.fabrik.form.card.R
import com.fabrik.form.card.model.SecurityCodeError
import com.fabrik.form.card.ui.component.Button
import com.fabrik.form.card.ui.component.NavButtons
import com.fabrik.form.card.ui.component.TextButton

@Composable
fun SecurityPane(
    securityCode: InputFieldValue<SecurityCodeError>,
    securityCodeLength: Int,
    onSecurityCodeChanged: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(all = MaterialTheme.spacers.medium)) {
        DecoratedTextField(
            isError = !securityCode.isValid,
            label = { TextFieldLabel(text = stringResource(R.string.security_code)) },
            textField = {
                TextField(
                    value = securityCode.value,
                    onValueChange = { newValue ->
                        onSecurityCodeChanged(newValue.filter { it.isDigit() }.take(securityCodeLength))
                    },
                    placeholder = { TextFieldHint(text = stringResource(R.string.security_code_hint)) },
                    isError = !securityCode.isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                )
            },
            error = {
                val error = securityCode.error!!
                val errorText = when (error) {
                    SecurityCodeError.Empty -> stringResource(R.string.security_code_empty_error)
                    SecurityCodeError.InvalidLength -> stringResource(R.string.security_code_invalid_length_error)
                }
                TextFieldError(text = errorText)
            },
        )
        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))
        NavButtons(
            back = {
                TextButton(
                    text = stringResource(R.string.card_form_back),
                    onClick = onBack
                )
            },
            next = {
                Button(
                    text = stringResource(R.string.card_form_next),
                    onClick = onNext,
                    enabled = securityCode.isValid,
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun SecurityPanePreview() {
    Theme {
        Column {
            SecurityPane(
                securityCode = InputFieldValue(value = "123"),
                securityCodeLength = 3,
                onSecurityCodeChanged = {},
                onNext = {},
                onBack = {}
            )

            SecurityPane(
                securityCode = InputFieldValue(
                    value = "",
                    error = SecurityCodeError.Empty
                ),
                securityCodeLength = 3,
                onSecurityCodeChanged = {},
                onNext = {},
                onBack = {}
            )

            SecurityPane(
                securityCode = InputFieldValue(
                    value = "123",
                    error = SecurityCodeError.InvalidLength
                ),
                securityCodeLength = 4,
                onSecurityCodeChanged = {},
                onNext = {},
                onBack = {}
            )
        }
    }
}
