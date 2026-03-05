package com.buildkt.electronics.feature.checkout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@Composable
@MviScreen(
    uiState = CheckoutUiState::class,
    intent = CheckoutIntent::class,
)
fun CheckoutPane(
    @NavArgument productId: String,
    state: CheckoutUiState,
    onIntent: (CheckoutIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(productId) {
        onIntent(CheckoutIntent.LoadCheckoutInfo(productId))
    }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Checkout",
        onBackClicked = { onIntent(CheckoutIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        content = {
            if (state.isLoading) {
                LoadingIndicator()
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item { ProductSummarySection(state) }
                        item { DeliveryDetailsSection(state, onIntent) }
                        item { PaymentSection(state, onIntent) }
                        item { OrderSummarySection(state) }
                    }

                    Button(
                        onClick = { onIntent(CheckoutIntent.PlaceOrderClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.spacers.medium),
                        text = "Place Order",
                    )
                }
            }
        },
    )
}

@Composable
private fun ProductSummarySection(state: CheckoutUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacers.medium),
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = state.productImageUrl,
                contentDescription = state.productName,
                modifier = Modifier
                    .size(80.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop,
            )

            Spacer(modifier = Modifier.width(MaterialTheme.spacers.medium))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.productName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = state.productPrice,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun DeliveryDetailsSection(state: CheckoutUiState, onIntent: (CheckoutIntent) -> Unit) {
    Column(modifier = Modifier.padding(vertical = MaterialTheme.spacers.medium)) {
        Text(
            text = "Delivery Details",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

        CheckoutRow(
            icon = Icons.Outlined.LocationOn,
            title = state.deliveryAddress,
            subtitle = "Home",
            onClick = { onIntent(CheckoutIntent.AddressClicked) },
        )
        CheckoutRow(
            icon = Icons.Outlined.Phone,
            title = state.phoneNumber,
            onClick = { onIntent(CheckoutIntent.PhoneNumberClicked) },
        )
        CheckoutRow(
            icon = Icons.Outlined.Schedule,
            title = "Delivery time",
            trailingText = state.deliveryTime,
            showNavigateIcon = false,
            onClick = { onIntent(CheckoutIntent.DeliveryTimeClicked) },
        )
    }
}

@Composable
private fun PaymentSection(state: CheckoutUiState, onIntent: (CheckoutIntent) -> Unit) {
    Column(modifier = Modifier.padding(vertical = MaterialTheme.spacers.medium)) {
        Text(
            text = "Payment",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

        CheckoutRow(
            icon = Icons.Outlined.CreditCard,
            title = state.paymentMethod,
            onClick = { onIntent(CheckoutIntent.PaymentMethodClicked) },
        )
    }
}

@Composable
private fun OrderSummarySection(state: CheckoutUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacers.medium),
    ) {
        Text(
            text = "Order Summary",
            style = MaterialTheme.typography.titleMedium,
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        PriceRow(label = "Subtotal", amount = state.subtotal)
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        PriceRow(label = "Service Fee", amount = state.serviceFee)
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        PriceRow(label = "Total", amount = state.total, isBold = true)
    }
}

@Composable
private fun CheckoutRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    showNavigateIcon: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MaterialTheme.spacers.medium, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(MaterialTheme.spacers.medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailingText?.let {
            Text(text = it, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
        }
        if (showNavigateIcon) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
            )
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    amount: String,
    isBold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            style = if (isBold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = amount,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            style = if (isBold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
        )
    }
}
