package com.buildkt.habit.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildkt.habit.domain.SetupProgress
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text as DSText
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val pixelColors = listOf(
    Color(0xFFF44336),
    Color(0xFFFF9800),
    Color(0xFFFFEB3B),
    Color(0xFF4CAF50),
    Color(0xFF00BCD4),
    Color(0xFF2196F3),
    Color(0xFF9C27B0),
    Color(0xFFE91E63),
    Color(0xFF795548),
)

@Composable
@MviScreen(
    uiState = SettingsUiState::class,
    intent = SettingsIntent::class,
)
fun SettingsPane(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(SettingsIntent.PaneLaunched) }
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "",
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacers.medium)
                    .verticalScroll(rememberScrollState()),
            ) {
                DSText(
                    text = "SETTINGS",
                    style = TextStyle.Title,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = MaterialTheme.spacers.small),
                )
                SettingsRow(
                    leadingContent = { ProPixelLogo() },
                    title = "SUBSCRIBE TO HABIT PIXEL PRO",
                    subtitle = "FEATURES, INCLUDING UNLIMITED HABITS, ANALYTIC...",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Settings, tint = Color(0xFFFF9800)) },
                    title = "GENERAL",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Palette, tint = Color(0xFF4CAF50)) },
                    title = "THEME + FONT",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Language, tint = Color(0xFF00BCD4)) },
                    title = "LANGUAGE",
                    subtitle = state.languageLabel,
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Extension, tint = Color(0xFFE91E63)) },
                    title = "WIDGETS",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.List, tint = Color(0xFF4CAF50)) },
                    title = "SETUP APP",
                    subtitle = state.setupProgress?.let { "${it.completedSteps}/${it.totalSteps}" } ?: "2/4",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Notifications, tint = Color(0xFF4CAF50)) },
                    title = "NOTIFICATIONS",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.SyncAlt, tint = Color(0xFF9C27B0)) },
                    title = "ADVANCED",
                    onClick = { },
                )

                SectionHeader("HABITS & CATEGORIES")
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.SwapVert, tint = Color(0xFF2196F3)) },
                    title = "REORDER HABITS",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.SwapVert, tint = Color(0xFFE91E63)) },
                    title = "REORDER CATEGORIES",
                    onClick = { },
                )
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.Archive, tint = Color(0xFFF44336)) },
                    title = "ARCHIVED HABITS",
                    onClick = { },
                )

                SectionHeader("DATA")
                SettingsRow(
                    leadingContent = { SettingsIconBox(icon = Icons.Outlined.SyncAlt, tint = Color(0xFF9C27B0)) },
                    title = "IMPORT/EXPORT DATA",
                    onClick = { },
                )

                SettingsBottomNav(
                    onHabitsClick = { onIntent(SettingsIntent.HabitsTabClicked) },
                    onAnalyticsClick = { onIntent(SettingsIntent.AnalyticsTabClicked) },
                )
            }
        },
    )
}

@Composable
private fun ProPixelLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            pixelColors.chunked(3).forEach { rowColors ->
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    rowColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(color, RoundedCornerShape(1.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsIconBox(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tint,
        )
    }
}

@Composable
private fun SettingsRow(
    leadingContent: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(MaterialTheme.spacers.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingContent()
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                Icons.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    DSText(
        text = title,
        style = TextStyle.BodySubtle,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacers.medium, bottom = MaterialTheme.spacers.extraSmall),
    )
}

@Composable
private fun SettingsBottomNav(
    onHabitsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        listOf(
            Triple("HABITS", Icons.Outlined.Star, onHabitsClick),
            Triple("ANALYTICS", Icons.Outlined.Refresh, onAnalyticsClick),
            Triple("SETTINGS", Icons.Outlined.Settings, null as (() -> Unit)?),
        ).forEach { (tab, icon, onClick) ->
            val isSelected = tab == "SETTINGS"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ) {
                Icon(
                    icon,
                    contentDescription = tab,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Preview(name = "Settings")
@Composable
private fun SettingsPanePreview() {
    ExtendedMaterialTheme {
        SettingsPane(
            state = SettingsUiState(
                setupProgress = SetupProgress(2, 4),
                languageLabel = "ENGLISH",
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
