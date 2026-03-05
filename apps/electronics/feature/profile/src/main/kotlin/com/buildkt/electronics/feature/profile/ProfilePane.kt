package com.buildkt.electronics.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.IconBox
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text as DesignText
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class,
)
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(ProfileIntent.PaneLaunched) }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    if (state.isThemeBottomSheetVisible) {
        val scope = rememberCoroutineScope()
        val sheetState = rememberModalBottomSheetState()
        ThemeModeBottomSheet(
            selectedMode = state.selectedThemeMode,
            onModeSelected = { onIntent(ProfileIntent.ThemeModeSelected(it)) },
            onDismiss = {
                scope.launch {
                    sheetState.hide()
                }.invokeOnCompletion { onIntent(ProfileIntent.ThemeBottomSheetDismissed) }
            },
        )
    }

    if (state.isLanguageBottomSheetVisible) {
        LanguageBottomSheet(
            selectedLanguage = state.selectedLanguage,
            onLanguageSelected = { onIntent(ProfileIntent.LanguageSelected(it)) },
            onDismiss = { onIntent(ProfileIntent.LanguageBottomSheetDismissed) },
        )
    }

    ScreenScaffold(
        modifier = modifier,
        title = "Profile",
        onBackClicked = null,
        isLoading = state.isLoading,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { onIntent(ProfileIntent.ListingTabClicked) },
                        label = "Browse",
                        icon = Icons.Outlined.Home,
                        selected = false,
                    )
                },
                navigationBarItem2 = {
                    NavigationBarItem(
                        onClick = { onIntent(ProfileIntent.CreatePublicationTabClicked) },
                        label = "Sell",
                        icon = Icons.Outlined.AddBox,
                        selected = false,
                    )
                },
                navigationBarItem3 = {
                    NavigationBarItem(
                        onClick = { },
                        label = "Profile",
                        icon = Icons.Outlined.AccountCircle,
                        selected = true,
                    )
                },
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                UserHeader(
                    isLoggedIn = state.isLoggedIn,
                    userName = state.userName,
                    userEmail = state.userEmail,
                    onLoginClicked = { onIntent(ProfileIntent.LoginClicked) },
                )

                if (state.isLoggedIn) {
                    SectionHeader("My Account")

                    ProfileListItem(
                        icon = Icons.Outlined.Favorite,
                        title = "Favorites",
                        trailingText = state.favoriteCount.toString(),
                        onClick = { onIntent(ProfileIntent.FavoritesClicked) },
                    )

                    ProfileListItem(
                        icon = Icons.Outlined.ShoppingBag,
                        title = "My Orders",
                        trailingText = state.orderCount.toString(),
                        onClick = { onIntent(ProfileIntent.MyOrdersClicked) },
                    )

                    ProfileListItem(
                        icon = Icons.Outlined.Inventory,
                        title = "My Items for Sale",
                        trailingText = state.myItemsCount.toString(),
                        onClick = { onIntent(ProfileIntent.MyItemsClicked) },
                    )
                }

                SectionHeader("Settings")

                ProfileListItem(
                    icon = Icons.Outlined.Palette,
                    title = "Theme",
                    subtitle = state.selectedThemeMode.displayName,
                    onClick = { onIntent(ProfileIntent.ThemeItemClicked) },
                )

                ProfileListItem(
                    icon = Icons.Outlined.Language,
                    title = "Language",
                    subtitle = state.selectedLanguage.displayName,
                    onClick = { onIntent(ProfileIntent.LanguageItemClicked) },
                )

                if (state.isLoggedIn) {
                    Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

                    ProfileListItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Log Out",
                        tint = MaterialTheme.colorScheme.error,
                        onClick = { onIntent(ProfileIntent.LogoutClicked) },
                    )
                }
            }
        },
    )
}

@Composable
private fun UserHeader(
    isLoggedIn: Boolean,
    userName: String,
    userEmail: String,
    onLoginClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacers.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        if (isLoggedIn) {
            Text(
                text = userName,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = userEmail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = "Guest",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
            androidx.compose.material3.TextButton(onClick = onLoginClicked) {
                Icon(Icons.Default.Login, contentDescription = null)
                Spacer(modifier = Modifier.size(MaterialTheme.spacers.extraSmall))
                Text("Sign in")
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    DesignText(
        text = title,
        style = TextStyle.Title,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacers.medium, bottom = MaterialTheme.spacers.extraSmall)
            .padding(horizontal = MaterialTheme.spacers.medium),
    )
}

@Composable
private fun ProfileListItem(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacers.medium),
        onClick = onClick,
        leadingContent = { IconBox(icon = icon) /* TODO , tint = tint */ },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailingText?.let {
                    DesignText(
                        text = it,
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.size(MaterialTheme.spacers.small))
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                )
            }
        },
        content = {
            DesignText(
                text = title,
                style = TextStyle.Body,
                color = tint,
            )
            subtitle?.let {
                DesignText(
                    text = it,
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeBottomSheet(
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacers.large)
                .padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            DesignText(text = "Select Theme", style = TextStyle.Title)

            ThemeModeListItem(
                icon = Icons.Outlined.LightMode,
                label = "Light",
                isSelected = selectedMode == ThemeMode.Light,
                onClick = { onModeSelected(ThemeMode.Light) },
            )

            ThemeModeListItem(
                icon = Icons.Outlined.DarkMode,
                label = "Dark",
                isSelected = selectedMode == ThemeMode.Dark,
                onClick = { onModeSelected(ThemeMode.Dark) },
            )

            ThemeModeListItem(
                icon = Icons.Outlined.BrightnessAuto,
                label = "System Default",
                isSelected = selectedMode == ThemeMode.Auto,
                onClick = { onModeSelected(ThemeMode.Auto) },
            )
        }
    }
}

@Composable
private fun ThemeModeListItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        leadingContent = { IconBox(icon = icon) },
        content = { DesignText(text = label, style = TextStyle.Body) },
        trailingContent = { RadioButton(selected = isSelected, onClick = null) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageBottomSheet(
    selectedLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacers.large)
                .padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            DesignText(text = "Select Language", style = TextStyle.Title)

            Language.entries.forEach { language ->
                ListItem(
                    onClick = { onLanguageSelected(language) },
                    leadingContent = { IconBox(icon = Icons.Outlined.Language) },
                    content = { DesignText(text = language.displayName, style = TextStyle.Body) },
                    trailingContent = {
                        RadioButton(selected = selectedLanguage == language, onClick = null)
                    },
                )
            }
        }
    }
}
