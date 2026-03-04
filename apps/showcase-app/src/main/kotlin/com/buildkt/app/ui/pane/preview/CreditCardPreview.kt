//package com.buildkt.app.ui.pane.preview.flow
//
//import androidx.compose.animation.AnimatedContent
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.animation.togetherWith
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material3.ColorScheme
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.res.stringResource
//import com.buildkt.app.R
//import com.buildkt.material3.ExtendedMaterialTheme
//import com.buildkt.form.card.ui.pane.CardExpiryPane
//import com.buildkt.form.card.ui.pane.CardNumberPane
//import com.buildkt.form.card.ui.pane.CardReviewPane
//import com.buildkt.form.card.ui.pane.InputFieldValue
//import com.buildkt.form.card.ui.pane.SecurityPane
//import kotlinx.coroutines.delay
//
//@Composable
//fun CreditCardPreview(
//    onLaunch: () -> Unit,
//    onTheme: () -> Unit,
//    colorScheme: ColorScheme,
//    modifier: Modifier = Modifier
//) {
//    FlowPreview(
//        title = stringResource(R.string.credit_card_preview_title),
//        shortDescription = stringResource(R.string.credit_card_preview_description),
//        onLaunch = onLaunch,
//        onTheme = onTheme,
//        modifier = modifier.fillMaxSize(),
//    ) {
//        ExtendedMaterialTheme(colorScheme) {
//            var contentIndex by remember { mutableIntStateOf(value = 1) }
//
//            LaunchedEffect(Unit) {
//                while (true) {
//                    delay(2000L) // Duration to show each composable
//                    contentIndex = contentIndex % 4 + 1
//                }
//            }
//
//            AnimatedContent(
//                targetState = contentIndex,
//                transitionSpec = {
//                    fadeIn(animationSpec = tween(800)) togetherWith fadeOut(
//                        animationSpec = tween(
//                            800
//                        )
//                    )
//                },
//            ) { index ->
//                when (index) {
//                    1 -> CardNumberPane(
//                        number = InputFieldValue(value = "4350 4034 2332 3443"),
//                        mask = "#### #### #### ####",
//                        onCardNumberChange = { },
//                        onNext = { }
//                    )
//
//                    2 -> SecurityPane(
//                        securityCode = InputFieldValue(value = "123"),
//                        securityCodeLength = 3,
//                        onSecurityCodeChanged = {},
//                        onNext = {},
//                        onBack = {}
//                    )
//
//                    3 -> CardExpiryPane(
//                        expiry = InputFieldValue(value = "12/25"),
//                        onExpiryChanged = {},
//                        onNext = {},
//                        onBack = {}
//                    )
//
//                    4 -> CardReviewPane(
//                        cardNumber = "**** **** **** 3443",
//                        expiryDate = "12/25",
//                        securityCode = "123",
//                        onFinish = {},
//                        onBack = {},
//                    )
//                }
//            }
//        }
//    }
//}