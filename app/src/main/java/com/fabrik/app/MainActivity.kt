package com.fabrik.app

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.fabrik.design.theme.Theme
import com.fabrik.design.theme.spacers
import com.fabrik.form.address.AddressRoute
import com.fabrik.form.address.addressRoute
import com.fabrik.form.billinginfo.BillingInfoRoute
import com.fabrik.form.billinginfo.billingInfoScreen
import com.fabrik.form.card.ui.pane.CardFormRoute.Companion.CreditCardGraph
import com.fabrik.form.card.ui.pane.cardForm
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.form.review.ui.MockReviewItemUiState
import com.fabrik.form.review.ui.ReviewLandingPane
import com.fabrik.form.review.ui.ReviewRatingPane
import com.fabrik.form.review.ui.ReviewSummaryPane
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { Theme { MainScreen() } }
    }
}

@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val insets = WindowInsets.systemBars.asPaddingValues()

    FormLanding(modifier = modifier
        .padding(paddingValues = insets)
        .fillMaxSize()
    )
}

@Composable
fun FormLanding(modifier: Modifier = Modifier) {
    Column(
        modifier.background(color = MaterialTheme.colorScheme.primary)
    ) {
        ScreenPreviewItem(title = "Review") {
            var contentIndex by remember { mutableStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(3000L) // Duration to show each composable
                    contentIndex = when (contentIndex) {
                        1 -> 2
                        2 -> 3
                        else -> 1
                    }
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(100)) togetherWith fadeOut(
                        animationSpec = tween(
                            100
                        )
                    )
                },
                label = "ComposableSwitcher"
            ) { index ->
                when (index) {
                    1 -> ReviewLandingPane(
                        state = MockReviewItemUiState,
                        onStartReview = { },
                    )

                    2 -> ReviewRatingPane(
                        state = ReviewRatingUiState(
                            rating = 3,
                            description = "Here goes a small review of the product that we have just bought: The product works as expected, and the customer service is very helpful."
                        ),
                        errors = null,
                        onRatingSelected = { rating -> },
                        onDescriptionChanged = { description -> },
                        onReviewFinished = {},
                    )

                    3 -> ReviewSummaryPane(
                        state = ReviewRatingUiState(
                            rating = 4,
                            description = "Here goes a small review of the product that we have just bought: The product works as expected, and the customer service is very helpful."
                        ),
                        modifier = Modifier.padding(all = MaterialTheme.spacers.md),
                        onSubmitReview = { },
                        onChangeReview = { },
                    )
                }
            }
        }

//        ScreenPreviewItem(title = "Address") {
//            // Text("Coming soon..", style = MaterialTheme.typography.bodyMedium)
//            val navController = rememberNavController()
//
//            NavHost(navController = navController, startDestination = AddressRoute) {
//                addressRoute(navController) { message -> }
//            }
//        }
//
//        ScreenPreviewItem(title = "Billing Info") {
//            // Text("Coming soon..", style = MaterialTheme.typography.bodyMedium)
//            val navController = rememberNavController()
//
//            NavHost(navController = navController, startDestination = BillingInfoRoute) {
//                billingInfoScreen { }
//            }
//        }
//
//        ScreenPreviewItem(title = "Credit card") {
//            // Text("Coming soon..", style = MaterialTheme.typography.bodyMedium)
//            val navController = rememberNavController()
//
//            NavHost(navController = navController, startDestination = CreditCardGraph) {
//                cardForm(navController)
//            }
//        }
    }
}

@Composable
private fun ScreenPreviewItem(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(all = MaterialTheme.spacers.md),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.md)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Text(
            text = "A review product flow is a user-driven process where customers are prompted to rate and provide feedback on a product or experience, typically after usage, to help improve quality and inform other users.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = { },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.primary,
                )
            ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,

                    )
                    Text(text = "Theme")
                }
            }
            OutlinedButton(
                onClick = { },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.primary,
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.sm)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                    )
                    Text("Launch")
                }
            }
        }

        OutlinedCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.md),
                content = { content() }
            )
        }
    }
}