package com.fabrik.form.card.ui.pane

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.design.theme.Theme
import com.fabrik.design.theme.spacers
import com.fabrik.form.card.R
import com.fabrik.form.card.ui.component.Button
import com.fabrik.form.card.ui.component.CreditCard
import com.fabrik.form.card.ui.component.NavButtons
import com.fabrik.form.card.ui.component.TextButton

@Composable
fun CardReviewPane(
    cardNumber: String,
    expiryDate: String,
    securityCode: String,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(all = MaterialTheme.spacers.medium)) {
        CreditCard(
            cardNumber = cardNumber,
            expiryDate = expiryDate,
            securityCode = securityCode,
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
                    text = stringResource(R.string.card_form_finish),
                    onClick = onFinish,
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun CardReviewPanePreview() {
    Theme {
        CardReviewPane(
            cardNumber = "**** **** **** 3443",
            expiryDate = "12/25",
            securityCode = "123",
            onFinish = {},
            onBack = {},
        )
    }
}
