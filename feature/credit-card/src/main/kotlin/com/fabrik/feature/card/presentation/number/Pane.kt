package com.fabrik.feature.card.presentation.number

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
import com.fabrik.material3.components.TextFieldHelperText
import com.fabrik.material3.components.TextFieldHint
import com.fabrik.material3.components.TextFieldLabel
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.feature.card.domain.CardNumberError
import com.fabrik.feature.card.number.CardNumberIntent
import com.fabrik.feature.card.number.CardNumberReducer
import com.fabrik.feature.card.number.CardNumberUiState
import com.fabrik.feature.card.presentation.component.NavButtons
import com.fabrik.material3.components.Button
import com.fabrik.mvi.NavigablePane
import kotlin.text.iterator

@Composable
@NavigablePane(reducer = CardNumberReducer::class)
fun CardNumberPane(
    state: CardNumberUiState,
    onIntent: (CardNumberIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mask = "#### #### #### ####" // TODO

    Column(modifier.padding(all = MaterialTheme.spacers.medium)) {
        DecoratedTextField(
            isError = !state.input.isValid,
            label = { TextFieldLabel(text = "Card number") },
            textField = {
                TextField(
                    value = state.input.value,
                    onValueChange = { newValue ->
                        onIntent(CardNumberIntent.CardNumberChanged(newValue.filter { it.isDigit() }.take(mask.count({ it == '#'}))))
                    },
                    placeholder = { TextFieldHint(text = "4444 4444 4444 4444") },
                    isError = !state.input.isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = CardNumberVisualTransformation(mask)
                )
            },
            helperText = { TextFieldHelperText(text = "Enter card number") },
            error = {
                val error = state.input.error!!
                val errorText = when (error) {
                    CardNumberError.Empty -> "Card number cannot be empty"
                    CardNumberError.InvalidLuhn -> "Invalid card number"
                }

                TextFieldError(text = errorText)
            },
        )
        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))
        NavButtons(
            back = null,
            next = {
                Button(
                    text = "Next",
                    onClick = { onIntent(CardNumberIntent.CardNumberCompleted) },
                    enabled = state.input.isValid,
                )
            }
        )
    }
}

/*
val CardFormState.maskedCardNumber
    get() = cardNumber
        .value
        .takeLast(4)
        .padStart(cardNumber.value.length, '*')
        .chunked(4)
        .joinToString(" ")
 */

class CardNumberVisualTransformation(private val mask: String) : VisualTransformation {

    private val placeholderCount = mask.count { it == '#' }

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(placeholderCount)

        val formatted = buildString {
            var digitIndex = 0
            for (c in mask) {
                if (c == '#') {
                    if (digitIndex < digits.length) {
                        append(digits[digitIndex])
                        digitIndex++
                    } else {
                        break
                    }
                } else {
                    append(c)
                }
            }
        }

        val offsetMapping = CardNumberOffsetMapping(mask, digits)
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    private class CardNumberOffsetMapping(
        private val mask: String,
        private val digits: String
    ) : OffsetMapping {

        private val maskCharIndexes = mask.withIndex()
            .filter { it.value == '#' }
            .map { it.index }

        override fun originalToTransformed(offset: Int): Int {
            if (offset <= 0) return 0
            val clampedOffset = offset.coerceAtMost(digits.length)

            return if (clampedOffset == 0) {
                0
            } else {
                (maskCharIndexes.getOrElse(clampedOffset - 1) { mask.length } + 1)
                    .coerceAtMost(mask.length)
            }
        }

        override fun transformedToOriginal(offset: Int): Int {
            if (offset <= 0) return 0

            val firstMaskCharIndex = maskCharIndexes.firstOrNull() ?: 0

            if (offset <= firstMaskCharIndex) {
                return 0
            }

            val rawIndex = maskCharIndexes.count { it < offset }
            return rawIndex.coerceAtMost(digits.length)
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun CardNumberPanePreview() {
    ExtendedMaterialTheme {
        Column {
//            CardNumberPane(
//                number = InputFieldValue(value = "4350 4034 2332 3443"),
//                mask = "#### #### #### ####",
//                onCardNumberChange = { },
//                onNext = { },
//            )
//            CardNumberPane(
//                number = InputFieldValue(
//                    value = "",
//                    error = CardNumberError.Empty
//                ),
//                mask = "#### #### #### ####",
//                onCardNumberChange = { },
//                onNext = { },
//            )
//            CardNumberPane(
//                number = InputFieldValue(
//                    value = "4350 4034 2332 3443",
//                    error = CardNumberError.InvalidLuhn
//                ),
//                mask = "#### #### #### ####",
//                onCardNumberChange = { },
//                onNext = { },
//            )
        }
    }
}
