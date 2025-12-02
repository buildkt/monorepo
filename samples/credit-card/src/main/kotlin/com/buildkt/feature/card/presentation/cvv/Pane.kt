package com.buildkt.feature.card.presentation.cvv

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.feature.card.cvv.CardCvvReducer
import com.buildkt.feature.card.cvv.CvvIntent
import com.buildkt.feature.card.cvv.CvvUiState
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.tokens.spacers
import com.buildkt.feature.card.domain.CvvError
import com.buildkt.feature.card.presentation.component.NavButtons
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.TextField
import com.buildkt.mvi.NavigableComposable

@Composable
@NavigableComposable(reducer = CardCvvReducer::class)
fun CardCvvPane(
    state: CvvUiState,
    onIntent: (CvvIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(all = MaterialTheme.spacers.medium)) {
        val error = state.input.error!!
        val errorText = when (error) {
            CvvError.Empty -> "TODO()"
            CvvError.InvalidLength -> "TODO()"
        }

        TextField(
            label = "Security code",
            supportingText = "Ex. 435",
            value = state.input.value,
            onValueChange = { newValue ->
                onIntent(CvvIntent.CvvChanged(cvv = newValue.filter { it.isDigit() }.take(3))) // TODO
            },
            errorText = errorText,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
        )

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))

        NavButtons(
            back = {
                Button(
                    text = "Back",
                    onClick = { onIntent(CvvIntent.CvvExitWithoutSave) }
                )
            },
            next = {
                Button(
                    text = "Next",
                    onClick = { onIntent(CvvIntent.CvvCompleted) },
                    enabled = state.input.isValid,
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun SecurityPanePreview() {
    ExtendedMaterialTheme {
        Column {
//            SecurityPane(
//                securityCode = InputFieldValue(value = "123"),
//                securityCodeLength = 3,
//                onSecurityCodeChanged = {},
//                onNext = {},
//                onBack = {}
//            )
//
//            SecurityPane(
//                securityCode = InputFieldValue(
//                    value = "",
//                    error = SecurityCodeError.Empty
//                ),
//                securityCodeLength = 3,
//                onSecurityCodeChanged = {},
//                onNext = {},
//                onBack = {}
//            )
//
//            SecurityPane(
//                securityCode = InputFieldValue(
//                    value = "123",
//                    error = SecurityCodeError.InvalidLength
//                ),
//                securityCodeLength = 4,
//                onSecurityCodeChanged = {},
//                onNext = {},
//                onBack = {}
//            )
        }
    }
}
