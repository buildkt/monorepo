package com.fabrik.feature.address.presentation.listing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.Text
import com.fabrik.material3.components.TextStyle
import com.fabrik.material3.components.TopAppBar
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.flow.flowOf

@NavigablePane(reducer = AddressListReducer::class)
@Composable
fun AddressListPane(
    state: AddressListUiState,
    onIntent: (AddressListIntent) -> Unit
) {
    LaunchedEffect(Unit) { onIntent(AddressListIntent.PaneLaunched) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Addresses",
                onBackClicked = { onIntent(AddressListIntent.BackClicked) }
            )
        },
        bottomBar = {
            Button(
                text = "Add new address",
                onClick = { onIntent(AddressListIntent.AddNewAddressClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium)
            )
        }
    ) { paddingValues ->
        val addresses by state.addresses.collectAsState(initial = emptyList())

        when {
            state.isLoading -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    items(count = 4) {
                        AddressItemRowPlaceholder()
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 48.dp)
                        )
                    }
                }
            }
            addresses.isEmpty() -> {
                EmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(all = MaterialTheme.spacers.large)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    item {
                        Text(
                            text = "Saved addresses",
                            style = TextStyle.Title,
                            modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                        )
                    }
                    items(items = addresses, key = { it.id }) { address ->
                        AddressItemRow(
                            address = address,
                            onAddressClicked = { onIntent(AddressListIntent.AddressClicked(addressId = address.id)) },
                            onEditClicked = { onIntent(AddressListIntent.EditAddressClicked(addressId = address.id)) }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 48.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressItemRow(
    address: AddressListUiState.AddressItem,
    onAddressClicked: () -> Unit,
    onEditClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    AddressItemRowScaffold(
        icon = {
            val tint = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Address",
                modifier = Modifier.size(24.dp),
                tint = tint
            )
        },
        title = {
            val fontWeight = if (address.isSelected) FontWeight.Bold else FontWeight.Normal
            Text(
                text = address.street,
                style = TextStyle.Body,
                //style = MaterialTheme.typography.bodyLarge.copy(fontWeight = fontWeight),
                color = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        },
        description = {
            Text(
                text = address.city,
                style = TextStyle.BodySubtle,
                color = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        edit = {
            IconButton(onClick = onEditClicked) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit address",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAddressClicked)
            .padding(all = MaterialTheme.spacers.medium),
    )
}

@Composable
private fun AddressItemRowPlaceholder(modifier: Modifier = Modifier) {
    AddressItemRowScaffold(
        icon = {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .placeholder(true, shape = MaterialTheme.shapes.extraLarge)
            )
        },
        title = {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(20.dp)
                    .placeholder(true)
            )
        },
        description = {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(16.dp)
                    .placeholder(true)
            )
        },
        edit = {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .placeholder(true, shape = MaterialTheme.shapes.extraLarge)
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacers.medium),
    )
}

@Composable
private fun AddressItemRowScaffold(
    icon: @Composable () -> Unit,
    title: @Composable () -> Unit,
    description: @Composable () -> Unit,
    edit: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        icon()

        Column(modifier = Modifier.weight(1f)) {
            title()
            description()
        }

        edit()
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    title: String = "No addresses yet",
    subtitle: String = "When you add a new address, it will appear here."
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))
        Text(
            text = title,
            style = TextStyle.Title,
            //textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        Text(
            text = subtitle,
            style = TextStyle.BodySubtle,
           // textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
}

@Composable
private fun Modifier.placeholder(
    enabled: Boolean,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    shape: Shape = MaterialTheme.shapes.small
): Modifier = if (enabled) {
    this
        .shimmer()
        .background(color = color, shape = shape)
} else {
    this
}

@Preview(name = "Loaded State", showBackground = true)
@Composable
private fun AddressListPanePreview() = ExtendedMaterialTheme {
    AddressListPane(
        state = AddressListUiState(
            isLoading = false,
            addresses = flowOf(
                listOf(
                    AddressListUiState.AddressItem("1", "Main Street 123", "Berlin, 10115", isSelected = true),
                    AddressListUiState.AddressItem("2", "Alexanderplatz 1", "Berlin, 10178", isSelected = false),
                    AddressListUiState.AddressItem("3", "Side Alley 45", "Hamburg, 20457", isSelected = false)
                )
            )
        ),
        onIntent = {}
    )
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun AddressListPaneLoadingPreview() = ExtendedMaterialTheme {
    AddressListPane(
        state = AddressListUiState(isLoading = true),
        onIntent = {}
    )
}

@Preview(name = "Empty State", showBackground = true)
@Composable
private fun AddressListPaneEmptyPreview() = ExtendedMaterialTheme {
    AddressListPane(
        state = AddressListUiState(
            isLoading = false,
            addresses = flowOf(emptyList())
        ),
        onIntent = {}
    )
}
