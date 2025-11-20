package com.fabrik.feature.card.presentation.expiry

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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.components.DecoratedTextField
import com.fabrik.material3.components.TextFieldError
import com.fabrik.material3.components.TextFieldHint
import com.fabrik.material3.components.TextFieldLabel
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.feature.card.domain.ExpiryCodeError
import com.fabrik.feature.card.presentation.component.NavButtons
import com.fabrik.feature.card.expiry.CardExpiryReducer
import com.fabrik.feature.card.expiry.ExpiryIntent
import com.fabrik.feature.card.expiry.ExpiryUiState
import com.fabrik.material3.components.Button
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = CardExpiryReducer::class)
fun CardExpiryPane(
    state: ExpiryUiState,
    onIntent: (ExpiryIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(all = MaterialTheme.spacers.medium)) {
        DecoratedTextField(
            isError = !state.input.isValid,
            label = { TextFieldLabel(text = "Expiry") },
            textField = {
                TextField(
                    value = state.input.value,
                    onValueChange = { newValue ->
                        onIntent(ExpiryIntent.ExpiryChanged(expiry = newValue.filter { it.isDigit() }.take(4)))
                    },
                    placeholder = { TextFieldHint(text = "12/34") },
                    isError = !state.input.isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = ExpiryDateVisualTransformation()
                )
            },
            error = {
                val error = state.input.error!!
                val errorText = when (error) {
                    ExpiryCodeError.Empty -> "TODO()"
                    ExpiryCodeError.Expired -> "TODO()"
                    ExpiryCodeError.InvalidMonth -> "TODO()"
                    ExpiryCodeError.Malformed -> "TODO()"
                }

                TextFieldError(text = errorText)
            },
        )
        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))
        NavButtons(
            back = {
                Button(
                    text = "Back",
                    onClick = { onIntent(ExpiryIntent.ExpiryExitWithoutSave) }
                )
            },
            next = {
                Button(
                    text = "Next",
                    onClick = {  onIntent(ExpiryIntent.ExpiryCompleted) },
                    enabled = state.input.isValid,
                )
            }
        )
    }
}

/*
val CardFormState.maskedExpiry: String
    get() {
        val digits = cardExpiry.value.filter { it.isDigit() }.take(4)

        return when (digits.length) {
            0 -> ""
            1, 2 -> digits
            in 3..4 -> "${digits.substring(0, 2)}/${digits.substring(2)}"
            else -> ""
        }
    }
 */

private class ExpiryDateVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(4)

        val formatted = buildString {
            for (i in digits.indices) {
                append(digits[i])
                if (i == 1 && digits.length > 2) {
                    append("/")
                }
            }
        }

        val offsetMapping = ExpiryDateOffsetMapping(digits)
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    private class ExpiryDateOffsetMapping(private val digits: String) : OffsetMapping {

        override fun originalToTransformed(offset: Int): Int {
            val cleanOffset = offset.coerceIn(0, digits.length)
            return when {
                cleanOffset <= 2 -> cleanOffset
                cleanOffset in 3..4 -> cleanOffset + 1
                else -> digits.length + if (digits.length > 2) 1 else 0
            }
        }

        override fun transformedToOriginal(offset: Int): Int {
            return when {
                offset <= 2 -> offset
                offset in 3..5 -> offset - 1
                else -> digits.length
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun CardExpiryPanePreview() {
    ExtendedMaterialTheme {
        Column {
//            CardExpiryPane(
//                expiry = InputFieldValue(value = "12/25"),
//                onExpiryChanged = {},
//                onNext = {},
//                onBack = {}
//            )
//            CardExpiryPane(
//                expiry = InputFieldValue(
//                    value = "",
//                    error = CvvDateError.Empty
//                ),
//                onExpiryChanged = {},
//                onNext = {},
//                onBack = {}
//            )
//            CardExpiryPane(
//                expiry = InputFieldValue(
//                    value = "12-25",
//                    error = CvvDateError.Malformed
//                ),
//                onExpiryChanged = {},
//                onNext = {},
//                onBack = {}
//            )
//            CardExpiryPane(
//                expiry = InputFieldValue(
//                    value = "12/20",
//                    error = CvvDateError.Expired
//                ),
//                onExpiryChanged = {},
//                onNext = {},
//                onBack = {}
//            )
        }
    }
}
