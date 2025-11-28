package com.fabrik.feature.card.presentation.review

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.feature.card.component.CreditCard
import com.fabrik.feature.card.presentation.component.NavButtons
import com.fabrik.feature.card.review.CardReviewIntent
import com.fabrik.feature.card.review.CardReviewReducer
import com.fabrik.feature.card.review.CardReviewUiState
import com.fabrik.material3.components.Button
import com.fabrik.mvi.NavigableComposable

@Composable
@NavigableComposable(reducer = CardReviewReducer::class)
fun CardReviewPane(
    state: CardReviewUiState,
    onIntent: (CardReviewIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(all = MaterialTheme.spacers.medium)) {
        CreditCard(
            cardNumber = state.cardNumber,
            expiryDate = state.expiryDate,
            securityCode = state.securityCode,
        )
        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))
        NavButtons(
            back = {
                Button(
                    text = "Back",
                    onClick = { onIntent(CardReviewIntent.ExitWithoutSaving) }
                )
            },
            next = {
                Button(
                    text = "Next",
                    onClick = { onIntent(CardReviewIntent.Exit) },
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun CardReviewPanePreview() {
    ExtendedMaterialTheme {
       // CardReviewPane(
//            cardNumber = "**** **** **** 3443",
//            expiryDate = "12/25",
//            securityCode = "123",
//            onFinish = {},
//            onBack = {},
      //  )
    }
}
