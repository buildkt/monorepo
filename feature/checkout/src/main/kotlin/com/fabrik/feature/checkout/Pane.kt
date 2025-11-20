package com.fabrik.feature.checkout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabrik.mvi.NavigablePane

@OptIn(ExperimentalMaterial3Api::class)
@NavigablePane(reducer = CheckoutReducer::class)
@Composable
fun CheckoutPane(
    restaurantId: String,
    state: CheckoutUiState,
    onIntent: (CheckoutIntent) -> Unit
) {
    LaunchedEffect(restaurantId) {
        onIntent(CheckoutIntent.LoadCheckoutInfo(restaurantId))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Checkout") },
            navigationIcon = {
                IconButton(onClick = { onIntent(CheckoutIntent.BackClicked) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )
                }
            },
        )

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                item { DeliveryDetailsSection(state, onIntent) }
                item { OrderSummarySection(state, onIntent) }
                item { PaymentSection(state, onIntent) }
            }

            Button(
                onClick = { onIntent(CheckoutIntent.PlaceOrderClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(text = "Place order and pay")
            }
        }
    }
}

@Composable
private fun DeliveryDetailsSection(state: CheckoutUiState, onIntent: (CheckoutIntent) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        CheckoutRow(
            icon = Icons.Outlined.LocationOn,
            title = state.deliveryAddress,
            subtitle = "Zaandam",
            onClick = { onIntent(CheckoutIntent.AddressClicked) }
        )
        CheckoutRow(
            icon = Icons.Outlined.Phone,
            title = state.phoneNumber,
            onClick = { onIntent(CheckoutIntent.PhoneNumberClicked) }
        )
        CheckoutRow(
            icon = Icons.Outlined.Schedule,
            title = "Delivery time",
            trailingText = state.deliveryTime,
            onClick = { onIntent(CheckoutIntent.DeliveryTimeClicked) }
        )
    }
    Divider(thickness = 8.dp, color = MaterialTheme.colorScheme.surfaceVariant)
}

@Composable
private fun OrderSummarySection(state: CheckoutUiState, onIntent: (CheckoutIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onIntent(CheckoutIntent.OrderSummaryClicked) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Storefront,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = state.restaurantName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${state.restaurantItemCount} items",
                style = MaterialTheme.typography.bodyLarge
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Expand order summary"
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        CheckoutRow(
            icon = Icons.Outlined.CardGiftcard,
            title = "Send as a gift",
            subtitle = "And customize a digital card",
            onClick = { onIntent(CheckoutIntent.SendAsGiftClicked) }
        )
        CheckoutRow(
            icon = Icons.Outlined.ConfirmationNumber,
            title = "Add promo code",
            onClick = { onIntent(CheckoutIntent.AddPromoCodeClicked) }
        )
        Spacer(modifier = Modifier.height(24.dp))
        PriceRow(label = "Subtotal", amount = state.subtotal)
        Spacer(modifier = Modifier.height(16.dp))
        PriceRow(label = "Marketplace Fee", amount = state.marketplaceFee, hasInfo = true)
        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))
        PriceRow(label = "Total", amount = state.total, isBold = true)
    }
    Divider(thickness = 8.dp, color = MaterialTheme.colorScheme.surfaceVariant)
}

@Composable
private fun PaymentSection(state: CheckoutUiState, onIntent: (CheckoutIntent) -> Unit) {
    CheckoutRow(
        modifier = Modifier.padding(vertical = 16.dp),
        icon = Icons.Outlined.CreditCard,
        title = state.paymentMethod,
        onClick = { onIntent(CheckoutIntent.PaymentMethodClicked) }
    )
}

@Composable
private fun CheckoutRow(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailingText?.let {
            Text(text = it, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Navigate"
        )
    }
}

@Composable
private fun PriceRow(label: String, amount: String, isBold: Boolean = false, hasInfo: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            style = if (isBold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
        )
        if (hasInfo) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "More info",
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = amount,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            style = if (isBold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
        )
    }
}
